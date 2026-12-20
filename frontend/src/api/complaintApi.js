import api from "./client";
export const complaintApi={
 create:async(data,evidence)=>{if(!evidence)return (await api.post("/api/complaints",data)).data;const f=new FormData();f.append("data",new Blob([JSON.stringify(data)],{type:"application/json"}));f.append("evidence",evidence);return (await api.post("/api/complaints",f)).data;},
 mine:async()=>(await api.get("/api/complaints/mine")).data,
 admin:async()=>(await api.get("/api/admin/complaints")).data,
 decide:async(id,data)=>(await api.patch(`/api/admin/complaints/${id}`,data)).data,
 evidence:async(id)=>(await api.get(`/api/admin/complaints/${id}/evidence`,{headers:{"Cache-Control":"no-store"}})).data,
};
