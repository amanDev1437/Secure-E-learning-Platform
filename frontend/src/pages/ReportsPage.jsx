import { useEffect, useState } from "react";
import { apiFetch } from "../api";

export default function ReportsPage() {
  const [report, setReport] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    apiFetch("/reports/student")
      .then(setReport)
      .catch((err) => setError(err.message));
  }, []);

  if (error) {
    return <div className="alert alert-danger">{error}</div>;
  }

  if (!report) {
    return <div>Loading reports...</div>;
  }

  return (
    <div className="d-grid gap-4">
      <section className="hero-panel">
        <div>
          <p className="eyebrow mb-2">Student Analytics</p>
          <h2>{report.studentName}</h2>
          <p className="mb-0 text-secondary">Track attempts, averages, and pass status across all completed assessments.</p>
        </div>
      </section>

      <section className="row g-3">
        <div className="col-md-4"><div className="metric-card"><span>Exams taken</span><strong>{report.examsTaken}</strong></div></div>
        <div className="col-md-4"><div className="metric-card"><span>Average score</span><strong>{report.averageScore}%</strong></div></div>
        <div className="col-md-4"><div className="metric-card"><span>Published courses</span><strong>{report.coursesPublished}</strong></div></div>
      </section>

      <section className="panel-card">
        <h4>Performance history</h4>
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Exam</th>
                <th>Score</th>
                <th>Percentage</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {report.results.map((result) => (
                <tr key={result.resultId}>
                  <td>{result.examTitle}</td>
                  <td>{result.score}</td>
                  <td>{result.percentage}%</td>
                  <td>
                    <span className={`badge ${result.passed ? "text-bg-success" : "text-bg-danger"}`}>
                      {result.passed ? "Passed" : "Failed"}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
