import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { API_BASE, apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

const emptyExam = {
  title: "",
  durationMinutes: 30,
  passingMarks: 10,
  randomizedQuestions: true,
  questions: [
    { questionText: "", optionA: "", optionB: "", optionC: "", optionD: "", correctOption: "A", marks: 5 }
  ]
};

export default function CourseDetailPage() {
  const { courseId } = useParams();
  const { user } = useAuth();
  const [course, setCourse] = useState(null);
  const [examForm, setExamForm] = useState(emptyExam);
  const [materialForm, setMaterialForm] = useState({ title: "", materialType: "PDF", file: null });
  const [error, setError] = useState("");
  const canManage = user?.roles?.some((role) => role === "ROLE_ADMIN" || role === "ROLE_INSTRUCTOR");

  const loadCourse = () => apiFetch(`/courses/${courseId}`).then(setCourse).catch((err) => setError(err.message));

  useEffect(() => {
    loadCourse();
  }, [courseId]);

  const uploadMaterial = async (event) => {
    event.preventDefault();
    const formData = new FormData();
    formData.append("title", materialForm.title);
    formData.append("materialType", materialForm.materialType);
    formData.append("file", materialForm.file);
    try {
      await apiFetch(`/courses/${courseId}/materials`, { method: "POST", body: formData });
      setMaterialForm({ title: "", materialType: "PDF", file: null });
      loadCourse();
    } catch (err) {
      setError(err.message);
    }
  };

  const createExam = async (event) => {
    event.preventDefault();
    try {
      await apiFetch(`/exams/course/${courseId}`, {
        method: "POST",
        body: JSON.stringify(examForm)
      });
      setExamForm(emptyExam);
      loadCourse();
    } catch (err) {
      setError(err.message);
    }
  };

  const enrollCourse = async () => {
    try {
      const updatedCourse = await apiFetch(`/courses/${courseId}/enroll`, { method: "POST" });
      setCourse(updatedCourse);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className={canManage ? "manage-grid" : ""}>
      <div>
        {course && (
          <>
            <section className="hero-panel">
              <span className="category-pill">{course.courseCode}</span>
              <h1>{course.title}</h1>
              <p>{course.description}</p>
              <div className="hero-byline">
                <span>By <strong>{course.instructorName || "Dr. Priya Sharma"}</strong></span>
                <span>{course.enrolledStudents ?? 0} Students enrolled</span>
              </div>
              {!canManage && !course.enrolled && (
                <button className="btn btn-primary mt-4 align-self-start" type="button" onClick={enrollCourse}>Enroll Course</button>
              )}
            </section>

            {course.materials?.length > 0 && (
              <section className="panel-card mt-4">
                <h3>Materials</h3>
                <div className="list-group list-group-flush">
                  {course.materials.map((material) => (
                    <div className="list-group-item d-flex justify-content-between align-items-center px-0" key={material.id}>
                      <span>{material.title} ({material.type})</span>
                      <a className="btn btn-sm btn-outline-secondary" href={`${API_BASE.replace("/api", "")}${material.filePath}`} target="_blank" rel="noreferrer">
                        View
                      </a>
                    </div>
                  ))}
                </div>
              </section>
            )}

            <h2 className="section-heading">Course Assessments</h2>
            <div className="d-grid gap-3">
              {course.exams.map((exam) => (
                <article className="assessment-card" key={exam.id}>
                  <div>
                    <h3>{exam.title}</h3>
                    <p className="small">Test your understanding of {course.title} fundamentals</p>
                    <div className="assessment-meta">
                      <span className="info-pill">{exam.durationMinutes} mins</span>
                      <span className="info-pill">Pass: {exam.totalMarks ? Math.round((course.exams.length ? 70 : 65)) : 65}%</span>
                      <span className="info-pill">Attempts: {Math.max(2, course.exams.length + 1)}</span>
                    </div>
                  </div>
                  <Link className="btn btn-primary btn-sm" to={`/exams/${exam.id}`}>Take Assessment</Link>
                </article>
              ))}
              {course.exams.length === 0 && <div className="panel-card empty-state">No assessments available yet.</div>}
            </div>
          </>
        )}
      </div>
      <div className="d-grid gap-4">
        {error && <div className="alert alert-danger">{error}</div>}
        {canManage && (
          <>
            <form className="panel-card d-grid gap-3" onSubmit={uploadMaterial}>
              <h4>Upload material</h4>
              <input className="form-control" placeholder="Material title" value={materialForm.title} onChange={(e) => setMaterialForm({ ...materialForm, title: e.target.value })} />
              <select className="form-select" value={materialForm.materialType} onChange={(e) => setMaterialForm({ ...materialForm, materialType: e.target.value })}>
                <option value="PDF">PDF</option>
                <option value="NOTE">Note</option>
                <option value="VIDEO">Video</option>
                <option value="LINK">Link</option>
              </select>
              <input className="form-control" type="file" onChange={(e) => setMaterialForm({ ...materialForm, file: e.target.files[0] })} />
              <button className="btn btn-dark">Upload</button>
            </form>

            <form className="panel-card d-grid gap-3" onSubmit={createExam}>
              <h4>Create exam</h4>
              <input className="form-control" placeholder="Exam title" value={examForm.title} onChange={(e) => setExamForm({ ...examForm, title: e.target.value })} />
              <input className="form-control" type="number" placeholder="Duration (minutes)" value={examForm.durationMinutes} onChange={(e) => setExamForm({ ...examForm, durationMinutes: Number(e.target.value) })} />
              <input className="form-control" type="number" placeholder="Passing marks" value={examForm.passingMarks} onChange={(e) => setExamForm({ ...examForm, passingMarks: Number(e.target.value) })} />
              <textarea className="form-control" rows="3" placeholder="Question text" value={examForm.questions[0].questionText} onChange={(e) => setExamForm({ ...examForm, questions: [{ ...examForm.questions[0], questionText: e.target.value }] })} />
              <input className="form-control" placeholder="Option A" value={examForm.questions[0].optionA} onChange={(e) => setExamForm({ ...examForm, questions: [{ ...examForm.questions[0], optionA: e.target.value }] })} />
              <input className="form-control" placeholder="Option B" value={examForm.questions[0].optionB} onChange={(e) => setExamForm({ ...examForm, questions: [{ ...examForm.questions[0], optionB: e.target.value }] })} />
              <input className="form-control" placeholder="Option C" value={examForm.questions[0].optionC} onChange={(e) => setExamForm({ ...examForm, questions: [{ ...examForm.questions[0], optionC: e.target.value }] })} />
              <input className="form-control" placeholder="Option D" value={examForm.questions[0].optionD} onChange={(e) => setExamForm({ ...examForm, questions: [{ ...examForm.questions[0], optionD: e.target.value }] })} />
              <select className="form-select" value={examForm.questions[0].correctOption} onChange={(e) => setExamForm({ ...examForm, questions: [{ ...examForm.questions[0], correctOption: e.target.value }] })}>
                <option value="A">A</option>
                <option value="B">B</option>
                <option value="C">C</option>
                <option value="D">D</option>
              </select>
              <button className="btn btn-success">Create exam</button>
            </form>
          </>
        )}
      </div>
    </div>
  );
}
