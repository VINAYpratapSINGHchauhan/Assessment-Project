<script lang="ts">
import { defineComponent, type PropType } from "vue";
import type { AuthUser } from "../types";

export default defineComponent({
  props: {
    items: {
      type: Array as PropType<
        { path: string; name: string; meta: { label?: string } }[]
      >,
      required: true,
    },
    user: { type: Object as PropType<AuthUser>, required: true },
    busy: Boolean,
  },
  emits: ["navigate", "logout"],
});
</script>
<template>
  <div class="flex h-full min-h-0 flex-col gap-6 px-4 py-6">
    <div class="flex items-center gap-3 px-2">
      <span class="grid h-10 w-10 place-items-center rounded-xl bg-indigo-600"
        ><i class="pi pi-graduation-cap text-xl"
      /></span>
      <div class="text-lg font-bold tracking-tight">
        CampusFlow
        <div class="text-xs font-normal text-slate-400">Academic workspace</div>
      </div>
    </div>
    <div class="px-2 text-xs font-semibold tracking-wider text-slate-400">
      {{ user.role }} WORKSPACE
    </div>
    <nav class="flex flex-col gap-1 overflow-auto">
      <RouterLink
        v-for="item in items"
        :key="item.path"
        :to="item.path"
        class="flex items-center gap-3 rounded-lg px-3 py-3 text-sm text-slate-300 transition-colors hover:bg-slate-800 hover:text-white"
        exact-active-class="!bg-indigo-600 !text-white"
        @click="$emit('navigate')"
      >
        <i
          :class="
            item.path.split('/').length === 2 ? 'pi pi-home' : 'pi pi-list'
          "
        />
        {{ item.meta.label || item.name }}
      </RouterLink>
    </nav>
    <div class="mt-auto border-t border-slate-700 pt-4">
      <div class="mb-4 flex items-center gap-3">
        <span
          class="grid h-10 w-10 shrink-0 place-items-center rounded-full bg-indigo-500/30 font-semibold"
          >{{ user.name.charAt(0).toUpperCase() }}</span
        >
        <div class="min-w-0">
          <div class="truncate text-sm font-semibold">{{ user.name }}</div>
          <div class="truncate text-xs text-slate-400">{{ user.email }}</div>
        </div>
      </div>
      <Button
        label="Sign out"
        icon="pi pi-sign-out"
        severity="secondary"
        outlined
        fluid
        :loading="busy"
        @click="$emit('logout')"
      />
    </div>
  </div>
</template>
