import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

const demoCourses = [
  {
    id: "python-demo",
    title: "Introduction to Python Programming",
    description: "Learn Python from scratch. Covers variables, loops, functions, OOP, and file handling. Perfect for beginners.",
    courseCode: "Programming",
    instructorName: "Dr. Priya Sharma",
    exams: [{ id: "python-quiz", title: "Python Basics Quiz", durationMinutes: 15, totalMarks: 10 }]
  },
  {
    id: "react-demo",
    title: "Web Development with React",
    description: "Build modern web applications using React. Learn JSX, hooks, state management, and API integration.",
    courseCode: "Web Development",
    instructorName: "Dr. Priya Sharma",
    exams: [{ id: "react-test", title: "React Fundamentals Test", durationMinutes: 20, totalMarks: 10 }]
  },
  {
    id: "database-demo",
    title: "Database Design and SQL",
    description: "Master relational database design, normalization, SQL queries, joins, and indexing strategies.",
    courseCode: "Database",
    instructorName: "Dr. Priya Sharma",
    exams: []
  }
];

function CourseCard({ course }) {
  const exams = course.exams || [];
  const enrolledCount = course.enrolledStudents ?? exams.length;
  return (
    <article className="course-card">
      <div className="course-art" aria-hidden="true" />
      <div className="course-card-body">
        <div className="course-meta">
          <span className="category-pill">{course.courseCode || "Course"}</span>
          <span className="small text-secondary">{enrolledCount} enrolled</span>
        </div>
        <h3>{course.title}</h3>
        <p>{course.description}</p>
        <div className="card-footer-line">
          <span>{course.instructorName || "Dr. Priya Sharma"}</span>
          {typeof course.id === "number" ? (
            <Link className="btn btn-primary btn-sm" to={`/courses/${course.id}`}>View Details</Link>
          ) : (
            <span className="btn btn-primary btn-sm disabled">View Details</span>
          )}
        </div>
      </div>
    </article>
  );
}

function HistoryPanel({ report }) {
  const results = report?.results || [];

  return (
    <section className="panel-card history-panel">
      <h3>Assessment History</h3>
      <p className="small">Review your past assessment results and scores.</p>
      {results.length === 0 ? (
        <div className="empty-state">No assessments taken yet.</div>
      ) : (
        <div className="mt-4">
          {results.map((result) => (
            <div className="history-row" key={result.resultId}>
              <div>
                <h3 className="mb-1">{result.examTitle}</h3>
                <p className="small">
                  {result.correctAnswers} of {result.totalQuestions} correct
                  {result.submittedAt ? `  |  ${new Date(result.submittedAt).toLocaleDateString()}` : ""}
                </p>
              </div>
              <div className="history-score">
                <strong>{Math.round(result.percentage)}%</strong>
                <span className={`status-badge ${result.passed ? "passed" : ""}`}>
                  {result.passed ? "PASSED" : "FAILED"}
                </span>
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

export default function DashboardPage() {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState("enrolled");
  const [courses, setCourses] = useState([]);
  const [report, setReport] = useState(null);
  const [dashboard, setDashboard] = useState(null);
  const [adminUsers, setAdminUsers] = useState([]);
  const [adminActivity, setAdminActivity] = useState([]);
  const [query, setQuery] = useState("");
  const [error, setError] = useState("");
  const isAdmin = user?.roles?.includes("ROLE_ADMIN");
  const isInstructor = user?.roles?.includes("ROLE_INSTRUCTOR");

  useEffect(() => {
    apiFetch("/dashboard")
      .then(setDashboard)
      .catch(() => setDashboard(null));

    apiFetch("/courses")
      .then(setCourses)
      .catch((err) => setError(err.message));

    if (user?.roles?.includes("ROLE_STUDENT")) {
      apiFetch("/reports/student")
        .then(setReport)
        .catch(() => setReport({ results: [] }));
    }

    if (user?.roles?.includes("ROLE_ADMIN")) {
      apiFetch("/admin/users")
        .then(setAdminUsers)
        .catch(() => setAdminUsers([]));
      apiFetch("/admin/activity")
        .then(setAdminActivity)
        .catch(() => setAdminActivity([]));
    }
  }, [user]);

  const visibleCourses = useMemo(() => {
    const source = courses.length > 0 ? courses : demoCourses;
    const normalizedQuery = query.trim().toLowerCase();
    if (!normalizedQuery) {
      return source;
    }
    return source.filter((course) => `${course.title} ${course.courseCode}`.toLowerCase().includes(normalizedQuery));
  }, [courses, query]);

  const enrolledCourses = visibleCourses.filter((course) => course.enrolled || (course.exams || []).length > 0);

  if (isAdmin) {
    return (
      <div>
        <header className="page-title">
          <h1>Admin Console</h1>
          <p>Monitor users, platform activity, courses, enrollments, and assessment usage.</p>
        </header>

        <section className="course-grid mb-4">
          {Object.entries(dashboard?.stats || {}).map(([label, value]) => (
            <div className="panel-card" key={label}>
              <p className="small text-uppercase fw-bold">{label.replace(/([A-Z])/g, " $1")}</p>
              <h1 className="mb-0">{value}</h1>
            </div>
          ))}
        </section>

        <section className="panel-card history-panel mb-4">
          <h3>Users</h3>
          {adminUsers.map((item) => (
            <div className="history-row" key={item.id}>
              <div>
                <h3 className="mb-1">{item.fullName}</h3>
                <p className="small">{item.username} | {item.roles?.join(", ")}</p>
              </div>
              <span className={`status-badge ${item.enabled ? "passed" : ""}`}>{item.enabled ? "ACTIVE" : "DISABLED"}</span>
            </div>
          ))}
        </section>

        <section className="panel-card history-panel">
          <h3>Security Activity Logs</h3>
          {adminActivity.slice(0, 10).map((item) => (
            <div className="history-row" key={item.id}>
              <div>
                <h3 className="mb-1">{item.action}</h3>
                <p className="small">{item.description} | {item.username} | {item.ipAddress}</p>
              </div>
              <span className="small text-secondary">{item.createdAt ? new Date(item.createdAt).toLocaleDateString() : ""}</span>
            </div>
          ))}
        </section>
      </div>
    );
  }

  if (isInstructor) {
    return (
      <div>
        <header className="page-title">
          <h1>Instructor Panel</h1>
          <p>Create courses, upload materials, and prepare assessments for students.</p>
        </header>

        <section className="course-grid mb-4">
          {Object.entries(dashboard?.stats || {}).map(([label, value]) => (
            <div className="panel-card" key={label}>
              <p className="small text-uppercase fw-bold">{label.replace(/([A-Z])/g, " $1")}</p>
              <h1 className="mb-0">{value}</h1>
            </div>
          ))}
        </section>

        <div className="course-grid">
          {visibleCourses.map((course) => (
            <CourseCard course={course} key={course.id} />
          ))}
        </div>
      </div>
    );
  }

  return (
    <div>
      <header className="page-title">
        <h1>My Learning</h1>
        <p>Track your progress and discover new skills.</p>
      </header>

      <div className="segmented-tabs" role="tablist" aria-label="Learning views">
        <button className={activeTab === "enrolled" ? "active" : ""} onClick={() => setActiveTab("enrolled")}>Enrolled</button>
        <button className={activeTab === "browse" ? "active" : ""} onClick={() => setActiveTab("browse")}>Browse</button>
        <button className={activeTab === "history" ? "active" : ""} onClick={() => setActiveTab("history")}>History</button>
      </div>

      {error && courses.length === 0 && <div className="alert alert-warning py-2">Showing sample courses because the course service is unavailable.</div>}

      {activeTab !== "history" && (
        <>
          {activeTab === "browse" && (
            <div className="search-box">
              <span aria-hidden="true">o</span>
              <input
                value={query}
                onChange={(event) => setQuery(event.target.value)}
                placeholder="Search courses by title or keyword..."
              />
            </div>
          )}
          <div className="course-grid">
            {(activeTab === "enrolled" ? enrolledCourses : visibleCourses).map((course) => (
              <CourseCard course={course} key={course.id} />
            ))}
          </div>
        </>
      )}

      {activeTab === "history" && <HistoryPanel report={report} />}
    </div>
  );
}
