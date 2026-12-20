package com.jugaadly.market.service;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.jugaadly.market.dto.*;
import com.jugaadly.market.entity.*;
import com.jugaadly.market.enums.ExchangeStatus;
import com.jugaadly.market.enums.Role;
import com.jugaadly.market.event.*;
import com.jugaadly.market.repository.*;
import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor
public class ComplaintService {
 private final ComplaintRepository complaints; private final ExchangeRepository exchanges;
 private final MaterialListingRepository listings; private final UserRepository users;
 private final PrivateUploadService uploads; private final ApplicationEventPublisher events;
 private final JdbcTemplate jdbc;
 @Transactional(rollbackFor=IOException.class)
 public ComplaintResponse create(Long userId, ComplaintRequest dto, MultipartFile evidence) throws IOException {
  User reporter=users.findById(userId).orElseThrow(); Long reported=dto.reportedUserId();
  if(dto.exchangeId()!=null){ Exchange ex=exchanges.findById(dto.exchangeId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Exchange not found"));
   var req=ex.getRequest(); Long buyer=req.getBuyer().getId(), supplier=req.getListing().getSupplier().getId();
   if(!userId.equals(buyer)&&!userId.equals(supplier)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Exchange participant required");
   if(ex.getStatus()!=ExchangeStatus.COMPLETED&&ex.getStatus()!=ExchangeStatus.DISPUTED) throw new ResponseStatusException(HttpStatus.CONFLICT,"Complaint requires a completed or disputed exchange");
   if(reported==null) reported=userId.equals(buyer)?supplier:buyer;
   if(!reported.equals(buyer)&&!reported.equals(supplier)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Reported user must be an exchange participant");
  }
  Long listingId=dto.listingId();
  if(listingId!=null){MaterialListing listing=listings.findById(listingId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Listing not found")); if(reported==null)reported=listing.getSupplier().getId();}
  if(reported!=null&&reported.equals(userId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"You cannot report yourself");
  Complaint c=new Complaint(); c.setReporterId(userId); c.setReportedUserId(reported);c.setListingId(listingId);c.setExchangeId(dto.exchangeId());c.setReason(dto.reason().trim());c.setDescription(dto.description().trim());c.setStatus("PENDING");c.setTicketId("JGD-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT));
  if(evidence!=null&&!evidence.isEmpty()){Map<String,Object> u=uploads.upload(evidence,"jugaadly/complaints/"+userId,false);c.setEvidencePublicId((String)u.get("public_id"));c.setEvidenceResourceType((String)u.get("resource_type"));}
  c=complaints.save(c);history(c,null,"Complaint submitted");String msg="Ticket "+c.getTicketId()+" · "+c.getReason()+" · status PENDING";
  notify(List.of(userId),"Complaint received",msg,c.getId()); notify(users.findByRoleAndActiveTrue(Role.ADMIN).stream().map(User::getId).toList(),"New complaint",msg,c.getId());
  users.findByRoleAndActiveTrue(Role.ADMIN).forEach(a->email(a.getEmail(),"New Jugaadly complaint",msg)); return response(c);
 }
 @Transactional(readOnly=true) public List<ComplaintResponse> mine(Long id){return complaints.findByReporterIdOrderByCreatedAtDesc(id).stream().map(this::response).toList();}
 @Transactional(readOnly=true) public List<ComplaintResponse> all(String status){return (status==null?complaints.findAllByOrderByCreatedAtDesc():complaints.findByStatusOrderByCreatedAtDesc(status)).stream().map(this::response).toList();}
 @Transactional public ComplaintResponse decide(Long id,Long admin,ComplaintDecisionRequest d){Complaint c=complaints.findByIdForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));String next=d.action().toUpperCase(Locale.ROOT);String remark=next.equals("REJECT")?d.reason():d.resolutionRemarks();if(next.equals("REJECT")&&(remark==null||remark.isBlank()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Rejection reason is required");if(next.equals("APPROVE")){if(!c.getStatus().equals("PENDING"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only pending complaints can be approved");c.setStatus("IN_PROGRESS");}else if(next.equals("REJECT")){if(!c.getStatus().equals("PENDING"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only pending complaints can be rejected");c.setStatus("REJECTED");c.setAdminReason(remark.trim());c.setResolvedAt(LocalDateTime.now());}else if(next.equals("RESOLVE")){if(!c.getStatus().equals("IN_PROGRESS")||remark==null||remark.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Resolution remarks are required for an approved complaint");c.setStatus("RESOLVED");c.setResolutionRemarks(remark.trim());c.setResolvedAt(LocalDateTime.now());}else throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown action");c.setAdminId(admin);c.setUpdatedAt(LocalDateTime.now());complaints.save(c);history(c,admin,remark);String message="Ticket "+c.getTicketId()+" · "+c.getReason()+" · "+c.getStatus()+". "+(remark==null?"Accepted for review":remark.trim());List<Long> recipients=new ArrayList<>();recipients.add(c.getReporterId());if(c.getReportedUserId()!=null)recipients.add(c.getReportedUserId());notify(recipients,"Complaint update",message,c.getId());for(Long uid:recipients)users.findById(uid).map(User::getEmail).ifPresent(email->email(email,"Jugaadly complaint update",message));return response(c);}
 @Transactional(readOnly=true) public String evidence(Long id){Complaint c=complaints.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ticket not found"));if(c.getEvidencePublicId()==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Evidence not found");return uploads.downloadUrl(c.getEvidencePublicId(),c.getEvidenceResourceType());}
 private void history(Complaint c,Long admin,String remarks){jdbc.update("INSERT INTO complaint_history (complaint_id,admin_id,status,remarks) VALUES (?,?,?,?)",c.getId(),admin,c.getStatus(),remarks);}
 private void notify(List<Long> ids,String title,String msg,Long id){events.publishEvent(new UserNotificationEvent(ids,title,msg,"COMPLAINT_UPDATED",id));}
 private void email(String to,String subject,String body){if(to!=null&&!to.isBlank())events.publishEvent(new MarketplaceEmailEvent(to,subject,body));}
 private ComplaintResponse response(Complaint c){String name=null,title=null;if(c.getReportedUserId()!=null)name=users.findById(c.getReportedUserId()).map(User::getName).orElse(null);if(c.getListingId()!=null)title=listings.findById(c.getListingId()).map(MaterialListing::getTitle).orElse(null);return new ComplaintResponse(c.getId(),c.getTicketId(),c.getReporterId(),c.getReportedUserId(),name,c.getListingId(),title,c.getExchangeId(),c.getReason(),c.getDescription(),c.getEvidencePublicId()!=null,c.getStatus(),c.getAdminId(),c.getAdminReason(),c.getResolutionRemarks(),c.getCreatedAt(),c.getUpdatedAt(),c.getResolvedAt());}
}
