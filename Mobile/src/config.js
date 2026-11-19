export const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL || "http://10.0.2.2:8080/api/mobile/v1"
).replace(/\/+$/, "");
