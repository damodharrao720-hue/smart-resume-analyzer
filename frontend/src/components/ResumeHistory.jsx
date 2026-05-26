import React, { useState, useEffect } from "react";
import { resumeService } from "../services/api";

export default function ResumeHistory({ onSelectResume }) {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchHistory();
  }, []);

  const fetchHistory = async () => {
    try {
      const response = await resumeService.getResumeHistory();
      setHistory(response.data);
    } catch (err) {
      setError("Error fetching resume history");
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="text-white">Loading...</div>;
  }

  if (error) {
    return <div className="text-red-400">{error}</div>;
  }

  return (
    <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
      <h2 className="text-2xl font-bold text-white mb-6">Resume History</h2>

      {history.length === 0 ? (
        <p className="text-gray-400">No resumes uploaded yet.</p>
      ) : (
        <div className="space-y-4">
          {history.map((item) => (
            <div
              key={item.resumeId}
              onClick={() => onSelectResume(item)}
              className="bg-gray-700 hover:bg-gray-600 rounded-lg p-4 cursor-pointer transition"
            >
              <div className="flex items-center justify-between">
                <div>
                  <h3 className="text-white font-semibold">{item.fileName}</h3>
                  <p className="text-gray-400 text-sm">
                    Uploaded: {new Date(item.uploadedAt).toLocaleDateString()}
                  </p>
                </div>
                <div className="text-right">
                  <p className="text-blue-400">
                    ATS Score:{" "}
                    <span className="font-bold">{item.latestAtsScore}</span>/100
                  </p>
                  <p className="text-green-400">
                    Match:{" "}
                    <span className="font-bold">
                      {item.latestMatchPercentage}%
                    </span>
                  </p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
