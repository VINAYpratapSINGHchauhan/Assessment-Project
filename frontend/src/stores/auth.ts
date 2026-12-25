import { defineStore } from "pinia";
import { api, TOKEN_KEY } from "../services/api";
import type { AuthUser } from "../types";

export const useAuth = defineStore("auth", {
  state() {
    return {
      user: null as AuthUser | null,
      token: sessionStorage.getItem(TOKEN_KEY) || "",
    };
  },
  getters: {
    dashboardPath(state): string {
      return state.user ? "/" + state.user.role.toLowerCase() : "/login";
    },
  },
  actions: {
    async login(email: string, password: string) {
      const { token, ...user } = await api<AuthUser & { token: string }>(
        "/auth/login",
        "POST",
        { email, password },
      );
      this.token = token;
      this.user = user;
      sessionStorage.setItem(TOKEN_KEY, token);
    },
    async restore() {
      if (this.token && !this.user) {
        try {
          this.user = await api<AuthUser>("/auth/me");
        } catch {
          this.clearSession();
        }
      }
    },
    async logout() {
      try {
        if (this.token) await api("/auth/logout", "POST");
      } catch (error) {
        if (this.token) throw error;
      }
      this.clearSession();
    },
    clearSession() {
      this.user = null;
      this.token = "";
      sessionStorage.removeItem(TOKEN_KEY);
    },
  },
});
