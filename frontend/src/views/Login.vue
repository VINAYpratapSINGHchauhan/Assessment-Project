<script lang="ts">
import { defineComponent } from "vue";
import { useAuth } from "../stores/auth";

export default defineComponent({
  data() {
    return { email: "", password: "", error: "", busy: false, auth: useAuth() };
  },
  methods: {
    async submit() {
      if (this.busy) return;
      this.error = "";
      this.busy = true;
      try {
        await this.auth.login(this.email.trim(), this.password);
        await this.$router.replace(this.auth.dashboardPath);
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.busy = false;
      }
    },
  },
});
</script>

<template>
  <main class="min-h-screen grid bg-white lg:grid-cols-2">
    <section
      class="hidden lg:flex flex-col justify-between bg-gradient-to-br from-slate-950 via-indigo-950 to-indigo-700 p-14 text-white"
    >
      <div class="flex items-center gap-3 font-bold text-2xl">
        <i class="pi pi-graduation-cap text-indigo-300" />CampusFlow
      </div>
      <div>
        <div class="mb-6 text-indigo-200 font-medium">
          YOUR CAMPUS, CONNECTED
        </div>
        <div class="mt-10 grid max-w-lg grid-cols-2 gap-4">
          <div
            v-for="item in [
              'Courses',
              'Attendance',
              'Assignments',
              'Announcements',
            ]"
            :key="item"
            class="rounded-xl border border-white/20 bg-white/10 p-5 text-sm font-semibold"
          >
            <i class="pi pi-check-circle mr-2 text-indigo-200" />{{ item }}
          </div>
        </div>
      </div>
      <span class="text-sm text-indigo-200"
        >CampusFlow · Academic workspace</span
      >
    </section>
    <section class="grid place-items-center px-6 py-10">
      <div class="w-full max-w-md">
        <div
          class="mb-8 flex items-center gap-2 font-bold text-xl text-indigo-700 lg:hidden"
        >
          <i class="pi pi-graduation-cap" /> CampusFlow
        </div>
        <h1 class="text-3xl font-bold tracking-tight text-slate-900">
          Sign in
        </h1>
        <p class="mb-8 mt-2 text-slate-500">Welcome</p>
        <Message v-if="error" severity="error" class="mb-4">{{
          error
        }}</Message>
        <form class="flex flex-col gap-5" @submit.prevent="submit">
          <div class="flex flex-col gap-2">
            <label for="email" class="text-sm font-medium">Email address</label
            ><InputText
              id="email"
              v-model="email"
              type="email"
              placeholder="you@campus.edu"
              required
              autocomplete="username"
              fluid
            />
          </div>
          <div class="flex flex-col gap-2">
            <label for="password" class="text-sm font-medium">Password</label
            ><Password
              inputId="password"
              v-model="password"
              :feedback="false"
              toggleMask
              autocomplete="current-password"
              required
              fluid
            />
          </div>
          <Button
            type="submit"
            label="Sign in"
            icon="pi pi-arrow-right"
            iconPos="right"
            :loading="busy"
            size="large"
          />
        </form>
        <p
          class="mt-6 rounded-xl border border-slate-200 bg-slate-50 p-4 text-sm text-slate-500"
        >
          Use the account provided by your institution's administrator.
        </p>
      </div>
    </section>
  </main>
</template>
