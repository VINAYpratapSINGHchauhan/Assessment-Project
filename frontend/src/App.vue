<script lang="ts">
import { defineComponent } from "vue";
import { useAuth } from "./stores/auth";
import { pages } from "./router";
import Sidebar from "./components/Sidebar.vue";

export default defineComponent({
  components: { Sidebar },
  data() {
    return { auth: useAuth(), drawer: false, signingOut: false };
  },
  computed: {
    nav() {
      return pages.filter((page) => page.meta.role === this.auth.user?.role);
    },
  },
  methods: {
    async logout() {
      if (this.signingOut) return;
      this.signingOut = true;
      try {
        await this.auth.logout();
        this.drawer = false;
        await this.$router.replace("/login");
      } catch (e) {
        this.$toast.add({
          severity: "error",
          summary: "Sign out failed",
          detail: (e as Error).message,
          life: 4000,
        });
      } finally {
        this.signingOut = false;
      }
    },
  },
});
</script>

<template>
  <section>
    <Toast position="top-right" />
    <div
      v-if="auth.user"
      class="min-h-screen bg-slate-50 text-slate-800 lg:grid lg:grid-cols-[240px_minmax(0,1fr)]"
    >
      <aside
        class="hidden lg:block sticky top-0 h-screen bg-slate-900 text-white"
      >
        <Sidebar
          :items="nav"
          :user="auth.user"
          :busy="signingOut"
          @logout="logout"
        />
      </aside>
      <Drawer
        v-model="drawer"
        header="CampusFlow"
        class="!bg-slate-900 !text-white"
      >
        <Sidebar
          :items="nav"
          :user="auth.user"
          :busy="signingOut"
          @navigate="drawer = false"
          @logout="logout"
        />
      </Drawer>
      <div class="min-w-0">
        <header
          class="sticky top-0 z-10 flex items-center justify-between gap-4 border-b border-slate-200 bg-white/95 px-4 py-3 sm:px-8"
        >
          <div class="flex items-center gap-3 min-w-0">
            <Button
              class="lg:!hidden"
              icon="pi pi-bars"
              text
              aria-label="Open navigation"
              @click="drawer = true"
            />
            <span class="truncate text-sm font-medium text-slate-500"
              >CampusFlow <span class="mx-2 text-slate-300">/</span
              ><strong class="text-slate-800">{{ $route.name }}</strong></span
            >
          </div>
          <Tag :value="auth.user.role" severity="secondary" />
        </header>
        <main class="mx-auto max-w-[1440px] min-w-0 px-4 py-6 sm:px-8 sm:py-8">
          <RouterView :key="$route.path" />
        </main>
      </div>
    </div>
    <RouterView v-else />
  </section>
</template>
