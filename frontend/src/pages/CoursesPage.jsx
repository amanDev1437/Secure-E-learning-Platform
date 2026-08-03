import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

const initialForm = { title: "", description: "", courseCode: "", published: true };

function CourseCard({ course, onEnroll }) {
  return (
    <article className="course-card">
      <div className="course-art" aria-hidden="true" />
      <div className="course-card-body">
        <div className="course-meta">
          <span className="category-pill">{course.courseCode || "Course"}</span>
          <span className="small text-secondary">{course.enrolledStudents ?? 0} enrolled</span>
        </div>
        <h3>{course.title}</h3>
        <p>{course.description}</p>
        <div className="card-footer-line">
          <span>{course.instructorName}</span>
          {course.enrolled ? (
            <Link className="btn btn-primary btn-sm" to={`/courses/${course.id}`}>View Details</Link>
          ) : (
            <button className="btn btn-primary btn-sm" type="button" onClick={() => onEnroll(course.id)}>Enroll</button>
          )}
        </div>
      </div>
    </article>
  );
}

export default function CoursesPage() {
  const [courses, setCourses] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [query, setQuery] = useState("");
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

  const enrollCourse = async (courseId) => {
    try {
      await apiFetch(`/courses/${courseId}/enroll`, { method: "POST" });
      loadCourses();
    } catch (err) {
      setError(err.message);
    }
  };

  const filteredCourses = useMemo(() => {
    const normalizedQuery = query.trim().toLowerCase();
    if (!normalizedQuery) {
      return courses;
    }
    return courses.filter((course) => `${course.title} ${course.courseCode}`.toLowerCase().includes(normalizedQuery));
  }, [courses, query]);

  return (
    <div className={canManage ? "manage-grid" : ""}>
      {canManage && (
        <form className="panel-card d-grid gap-3" onSubmit={createCourse}>
          <h3>Create course</h3>
          <input className="form-control" placeholder="Course title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <textarea className="form-control" rows="4" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <input className="form-control" placeholder="Course code" value={form.courseCode} onChange={(e) => setForm({ ...form, courseCode: e.target.value })} />
          <button className="btn btn-primary">Save course</button>
        </form>
      )}

      <div>
        <header className="page-title">
          <h1>My Learning</h1>
          <p>Track your progress and discover new skills.</p>
        </header>
        <div className="segmented-tabs" aria-hidden="true">
          <button>Enrolled</button>
          <button className="active">Browse</button>
          <button>History</button>
        </div>
        <div className="search-box">
          <span aria-hidden="true">o</span>
          <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search courses by title or keyword..." />
        </div>
        {error && <div className="alert alert-danger py-2">{error}</div>}
        <div className="course-grid">
          {filteredCourses.map((course) => (
            <CourseCard course={course} key={course.id} onEnroll={enrollCourse} />
          ))}
        </div>
      </div>
    </div>
  );
}
