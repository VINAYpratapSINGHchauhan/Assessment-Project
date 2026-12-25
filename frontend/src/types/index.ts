export type Role = "ADMIN" | "FACULTY" | "STUDENT";
export interface Department {
  id: number;
  name: string;
}
export interface User {
  id: number;
  name: string;
  email: string;
  role: Role;
  active: boolean;
  department: Department | null;
}
export type AuthUser = Pick<User, "id" | "name" | "email" | "role">;
export interface Course {
  id: number;
  courseName: string;
  courseCode: string | null;
  description: string | null;
  credits: number | null;
  semester: number;
  department: Department;
  faculty: User;
}
export interface Enrollment {
  id: number;
  student: User;
  course: Course;
  enrollmentDate: string;
  status: "ACTIVE" | "DROPPED";
}
export interface Attendance {
  id: number;
  enrollment: Enrollment;
  attendanceDate: string;
  status: "PRESENT" | "ABSENT" | "LATE";
}
export interface Assignment {
  id: number;
  title: string;
  description: string | null;
  course: Course;
  dueDate: string;
  maxMarks: number;
}
export interface Submission {
  id: number;
  assignment: Assignment;
  student: User;
  submittedAt: string;
  submissionText: string;
  marks: number | null;
  feedback: string | null;
}
export interface Announcement {
  id: number;
  title: string;
  message: string;
  createdBy: User;
  course: Course | null;
}
export type Row = Record<string, any>;
