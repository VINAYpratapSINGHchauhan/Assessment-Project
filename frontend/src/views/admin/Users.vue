<script lang="ts">
import { defineComponent } from "vue";
import { api } from "../../services/api";
import DataGrid from "../../components/DataGrid.vue";
import type { Department, Role, User } from "../../types";

export default defineComponent({
  components: { DataGrid },
  data() {
    return {
      rows: [] as User[],
      form: {
        name: "",
        email: "",
        password: "",
        role: "STUDENT" as Role,
        active: true,
        department: null as number | null,
      },
      error: "",
      loading: true,
      saving: false,
      editingId: null as number | null,
      departments: [] as Department[],
      columns: [
        { key: "name", label: "Name" },
        { key: "email", label: "Email" },
        { key: "role", label: "Role" },
        { key: "department.name", label: "Department" },
        { key: "active", label: "Active" },
      ],
    };
  },
  mounted() {
    this.load();
  },
  methods: {
    async load() {
      this.loading = true;
      this.error = "";
      try {
        this.rows = await api<User[]>("/users");
        this.departments = await api<Department[]>("/departments");
      } catch (e) {
        this.error = (e as Error).message;
      } finally {
        this.loading = false;
      }
    },
    reset() {
      this.form = {
        name: "",
        email: "",
        password: "",
        role: "STUDENT" as Role,
        active: true,
        department: null as number | null,
      };
      this.editingId = null;
    },
    edit(row: User) {
      this.editingId = row.id;
      this.form = {
        name: row.name,
        email: row.email,
        password: "",
        role: row.role,
        active: row.active,
        department: row.department?.id ?? null,
      };
      window.scrollTo({ top: 0, behavior: "smooth" });
    },
    async save() {
      if (this.saving) return;
      this.error = "";
      this.saving = true;
      try {
        await api(
          "/users" + (this.editingId ? "/" + this.editingId : ""),
          this.editingId ? "PUT" : "POST",
          {
            ...this.form,
            name: this.form.name.trim(),
            email: this.form.email.trim(),
            department: this.form.department
              ? { id: this.form.department }
              : null,
          },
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
    async status(row: User) {
      try {
        await api("/users/" + row.id + "/status", "PATCH", !row.active);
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
    <h1 class="text-2xl sm:text-3xl font-bold tracking-tight">Users</h1>
    <p class="mt-2 text-slate-500">Add and update users.</p>
    <Message v-if="error" severity="error" class="mt-4">{{ error }}</Message>
    <section
      class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm my-5"
    >
      <h2 class="mb-4 text-lg font-semibold">
        {{ editingId ? "Edit user" : "Add user" }}
      </h2>
      <form @submit.prevent="save">
        <div class="grid gap-4 md:grid-cols-2">
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="name">Name</label
            ><InputText
              id="name"
              maxlength="100"
              v-model="form.name"
              type="text"
              required
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="email">Email</label
            ><InputText
              id="email"
              maxlength="150"
              v-model="form.email"
              type="email"
              required
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="password">{{
              editingId
                ? "New password (leave blank to keep existing)"
                : "Initial password"
            }}</label
            ><Password
              inputId="password"
              v-model="form.password"
              :required="!editingId"
              :feedback="false"
              toggleMask
              fluid
            />
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="role">Role</label
            ><select
              id="role"
              v-model="form.role"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
              required
            >
              <option>ADMIN</option>
              <option>FACULTY</option>
              <option>STUDENT</option>
            </select>
          </div>
          <div
            class="flex min-w-0 flex-col gap-2 text-sm font-medium text-slate-700"
          >
            <label for="department">Department</label
            ><select
              id="department"
              v-model="form.department"
              class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm focus:border-indigo-500 focus:outline-none"
            >
              <option :value="null">No department</option>
              <option
                v-for="item in departments"
                :key="item.id"
                :value="item.id"
              >
                {{ item.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="mt-5 flex flex-wrap gap-2">
          <Button
            type="submit"
            :label="editingId ? 'Save changes' : 'Add user'"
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
      <h2 class="mb-4 text-lg font-semibold">Users list</h2>
      <Skeleton v-if="loading" height="140px" />
      <DataGrid v-else :rows="rows" :columns="columns">
        <template #actions="{ row }"
          ><div class="flex flex-wrap gap-2">
            <Button
              label="Edit"
              outlined
              size="small"
              @click="edit(row)"
            /><Button
              :label="row.active ? 'Deactivate' : 'Activate'"
              severity="secondary"
              size="small"
              @click="status(row)"
            /></div
        ></template>
      </DataGrid>
    </section>
  </div>
</template>
