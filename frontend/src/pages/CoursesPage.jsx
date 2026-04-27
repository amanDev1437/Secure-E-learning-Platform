import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

const initialForm = { title: "", description: "", courseCode: "", published: true };

export default function CoursesPage() {
  const [courses, setCourses] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState("");
  const { user } = useAuth();
  const canManage = user?.roles?.some((role) => role === "ROLE_ADMIN" || role === "ROLE_INSTRUCTOR");

  const loadCourses = () => apiFetch("/courses").then(setCourses).catch((err) => setError(err.message));

  useEffect(() => {
    loadCourses();
  }, []);

  const createCourse = async (event) => {
    event.preventDefault();
    const formData = new FormData();
    formData.append("payload", new Blob([JSON.stringify(form)], { type: "application/json" }));
    try {
      await apiFetch("/courses", { method: "POST", body: formData });
      setForm(initialForm);
      loadCourses();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="row g-4">
      <div className="col-lg-4">
        {canManage && (
          <form className="panel-card d-grid gap-3" onSubmit={createCourse}>
            <h4>Create course</h4>
            <input className="form-control" placeholder="Course title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
            <textarea className="form-control" rows="4" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            <input className="form-control" placeholder="Course code" value={form.courseCode} onChange={(e) => setForm({ ...form, courseCode: e.target.value })} />
            <button className="btn btn-primary">Save course</button>
          </form>
        )}
      </div>
      <div className="col-lg-8">
        {error && <div className="alert alert-danger">{error}</div>}
        <div className="row g-3">
          {courses.map((course) => (
            <div className="col-md-6" key={course.id}>
              <div className="course-card">
                <span className="badge text-bg-light">{course.courseCode}</span>
                <h4 className="mt-3">{course.title}</h4>
                <p className="text-secondary">{course.description}</p>
                <p className="small mb-3">Instructor: {course.instructorName}</p>
                <Link className="btn btn-outline-primary" to={`/courses/${course.id}`}>Open course</Link>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
