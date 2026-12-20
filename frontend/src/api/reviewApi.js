import api from "./client";

export const reviewApi={
  mine:async()=>(await api.get("/api/reviews")).data,
  supplier:async(supplierId)=>(await api.get(`/api/reviews/suppliers/${supplierId}`)).data,
  create:async(exchangeId,payload)=>(await api.post(`/api/reviews/exchanges/${exchangeId}`,payload)).data,
};
