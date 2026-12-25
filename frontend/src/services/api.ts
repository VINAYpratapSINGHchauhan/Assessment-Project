import axios from "axios";
import type { Row } from "../types";

export const TOKEN_KEY = "campusflow-token";

const client = axios.create({
  baseURL: (import.meta.env.VITE_API_BASE || "") + "/api",
  timeout: 15000,
  headers: { "Content-Type": "application/json" },
});

client.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(TOKEN_KEY);
  if (token && config.url !== "/auth/login") {
    config.headers.Authorization = "Bearer " + token;
  }
  return config;
});

export async function api<T = Row>(
  url: string,
  method = "GET",
  data?: unknown,
): Promise<T> {
  try {
    const response = await client.request<T>({ url, method, data });
    return response.data;
  } catch (error) {
    if (axios.isAxiosError(error)) {
      if (error.response?.status === 401 && url !== "/auth/login") {
        window.dispatchEvent(new Event("session-expired"));
      }
      throw new Error(
        error.response?.data?.message ||
          (!error.response ? "Cannot reach the server." : "Request failed."),
      );
    }
    throw error;
  }
}
