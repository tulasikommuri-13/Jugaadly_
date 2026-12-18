import api from "./client";

export const reviewApi={
  mine:async()=>(await api.get("/api/reviews")).data,
  create:async(exchangeId,payload)=>(await api.post(`/api/reviews/exchanges/${exchangeId}`,payload)).data,
};
