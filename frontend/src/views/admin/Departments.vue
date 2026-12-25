<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import DataGrid from "../../components/DataGrid.vue";
import type { Department } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      rows: [] as Department[],
      query: "",
      form: { name: "" },
      error: "",
      loading: true,
      saving: false,
      editingId: null as number | null,
      columns: [{ key: "name", label: "Department" }],
    };
  },
  computed: {
    filtered() {
      return this.rows.filter((d) =>
        d.name.toLowerCase().includes(this.query.trim().toLowerCase()),
      );
    },
  },
  mounted() {
    this.load();
  },
  methods: {
    async load() {
      this.loading = true;
      this.error = "";
      try {
        this.rows = await api<Department[]>("/departments");
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    reset() {
      this.form = { name: "" };
      this.editingId = null;
    },
    edit(row: Department) {
      this.editingId = row.id;
      this.form = { name: row.name };
      window.scrollTo({ top: 0, behavior: "smooth" });
    },
    async save() {
      if (this.saving) return;
      this.error = "";
      this.saving = true;
      try {
        await api(
          "/departments" + (this.editingId ? "/" + this.editingId : ""),
          this.editingId ? "PUT" : "POST",
          { name: this.form.name.trim() },
        );
        this.$toast.add({
          severity: "success",
          summary: "Record saved",
          life: 2500,
        });
        this.reset();
        await this.load();
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.saving = false;
      }
    },
    async remove(row: Department) {
      if (!confirm("Delete this department?")) return;
      try {
        await api("/departments/" + row.id, "DELETE");
        await this.load();
      } catch (e) {
        this.error = (e as Error).message;
      }
    },
  },
});
</script>

<template>
  <div>
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Departments</h1>
    <p class="mt-2 text-slate-500">
      Create and view departments and maintain academic records.
    </p>
    <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <h2 class="mb-4 text-lg font-semibold">
        {{ editingId ? "Edit department" : "Add department" }}
      </h2>
      <form @submit.prevent="save">
        <div class="grid gap-4 md:grid-cols-2">
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="name">Department name</label
            ><InputText
              id="name"
              maxlength="100"
              v-model="form.name"
              type="text"
              required
              fluid
            />
          </div>
        </div>
        <div class="mt-5 flex flex-wrap gap-2">
          <Button
            type="submit"
            :label="editingId ? 'Save changes' : 'Add department'"
            :loading="saving"
          /><Button
            v-if="editingId"
            label="Cancel"
            severity="secondary"
            outlined
            type="button"
            @click="reset"
          />
        </div>
      </form>
    </section>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <div class="mb-4 flex flex-wrap items-center justify-between gap-3">
        <h2 class="text-lg font-semibold">Departments list</h2>
        <InputText
          v-model="query"
          placeholder="Search departments"
          aria-label="Search departments"
        />
      </div>
      <Skeleton v-if="loading" height="140px" />
      <DataGrid v-else :rows="filtered" :columns="columns">
        <template #actions="{ row }"
          ><div class="flex flex-wrap gap-2">
            <Button
              label="Edit"
              outlined
              size="small"
              @click="edit(row)"
            /><Button
              label="Delete"
              severity="danger"
              outlined
              size="small"
              @click="remove(row)"
            /></div
        ></template>
      </DataGrid>
    </section>
  </div>
</template>
