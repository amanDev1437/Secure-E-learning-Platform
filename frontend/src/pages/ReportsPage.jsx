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
    return <div className="panel-card">Loading reports...</div>;
  }

  return (
    <div>
      <header className="page-title">
        <h1>My Learning</h1>
        <p>Track your progress and discover new skills.</p>
      </header>

      <div className="segmented-tabs" aria-hidden="true">
        <button>Enrolled</button>
        <button>Browse</button>
        <button className="active">History</button>
      </div>

      <section className="panel-card history-panel">
        <h3>Assessment History</h3>
        <p className="small">Review your past assessment results and scores.</p>
        {report.results.length === 0 ? (
          <div className="empty-state">No assessments taken yet.</div>
        ) : (
          <div className="mt-4">
            {report.results.map((result) => (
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
    </div>
  );
}
