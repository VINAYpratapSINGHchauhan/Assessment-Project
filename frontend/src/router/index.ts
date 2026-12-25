import { createRouter, createWebHistory } from "vue-router";
import { useAuth } from "../stores/auth";
const Login = () => import("../views/Login.vue");
const Dashboard = () => import("../views/Dashboard.vue");
const Users = () => import("../views/admin/Users.vue");
const Departments = () => import("../views/admin/Departments.vue");
const Courses = () => import("../views/admin/Courses.vue");
const Enrollments = () => import("../views/admin/Enrollments.vue");
const Attendance = () => import("../views/faculty/Attendance.vue");
const Assignments = () => import("../views/faculty/Assignments.vue");
const Submissions = () => import("../views/faculty/Submissions.vue");
const StudentCourses = () => import("../views/student/Courses.vue");
const StudentAttendance = () => import("../views/student/Attendance.vue");
const StudentAssignments = () => import("../views/student/Assignments.vue");
const StudentAnnouncements = () => import("../views/student/Announcements.vue");
export const pages = [
  { path: "/login", name: "Login", component: Login, meta: { role: "PUBLIC" } },
  {
    path: "/admin",
    name: "Admin Dashboard",
    component: Dashboard,
    meta: { role: "ADMIN" },
  },
  {
    path: "/admin/users",
    name: "Users",
    component: Users,
    meta: { role: "ADMIN" },
  },
  {
    path: "/admin/departments",
    name: "Departments",
    component: Departments,
    meta: { role: "ADMIN" },
  },
  {
    path: "/admin/courses",
    name: "Courses",
    component: Courses,
    meta: { role: "ADMIN" },
  },
  {
    path: "/admin/enrollments",
    name: "Enrollments",
    component: Enrollments,
    meta: { role: "ADMIN" },
  },
  {
    path: "/faculty",
    name: "Faculty Dashboard",
    component: Dashboard,
    meta: { role: "FACULTY" },
  },
  {
    path: "/faculty/attendance",
    name: "Faculty Attendance",
    component: Attendance,
    meta: { role: "FACULTY", label: "Attendance" },
  },
  {
    path: "/faculty/assignments",
    name: "Faculty Assignments",
    component: Assignments,
    meta: { role: "FACULTY", label: "Assignments" },
  },
  {
    path: "/faculty/submissions",
    name: "Submissions",
    component: Submissions,
    meta: { role: "FACULTY" },
  },
  {
    path: "/student",
    name: "Student Dashboard",
    component: Dashboard,
    meta: { role: "STUDENT" },
  },
  {
    path: "/student/courses",
    name: "My Courses",
    component: StudentCourses,
    meta: { role: "STUDENT" },
  },
  {
    path: "/student/attendance",
    name: "Student Attendance",
    component: StudentAttendance,
    meta: { role: "STUDENT", label: "Attendance" },
  },
  {
    path: "/student/assignments",
    name: "Student Assignments",
    component: StudentAssignments,
    meta: { role: "STUDENT", label: "Assignments" },
  },
  {
    path: "/student/announcements",
    name: "Announcements",
    component: StudentAnnouncements,
    meta: { role: "STUDENT" },
  },
];
const router = createRouter({ history: createWebHistory(), routes: pages });
router.beforeEach(async (to) => {
  const auth = useAuth();
  await auth.restore();
  if (!auth.user) return to.path === "/login" ? true : "/login";
  if (to.path === "/login" || to.meta.role !== auth.user.role)
    return auth.dashboardPath;
  return true;
});
export default router;
