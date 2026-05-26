import React, { useState } from "react";
import { resumeService } from "../services/api";
import { BarChart3 } from "lucide-react";

export default function ResumeAnalysis({ resume }) {
  const [jobDescription, setJobDescription] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [analysis, setAnalysis] = useState(null);

  const handleAnalyze = async (e) => {
    e.preventDefault();
    if (!jobDescription.trim()) {
      setError("Please enter a job description");
      return;
    }

    setLoading(true);
    setError("");
    try {
      const response = await resumeService.analyzeResume(
        resume.resumeId,
        jobDescription,
      );
      setAnalysis(response.data);
    } catch (err) {
      setError(err.response?.data?.error || "Error analyzing resume");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Job Description Input */}
      <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
        <h2 className="text-2xl font-bold text-white mb-6">Analyze Resume</h2>

        {error && (
          <div className="mb-4 p-4 bg-red-500 text-white rounded-lg">
            {error}
          </div>
        )}

        <form onSubmit={handleAnalyze} className="space-y-4">
          <div>
            <label className="block text-gray-300 mb-2">Job Description</label>
            <textarea
              value={jobDescription}
              onChange={(e) => setJobDescription(e.target.value)}
              placeholder="Paste the job description here..."
              className="w-full px-4 py-3 bg-gray-700 text-white rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 h-32"
            />
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 rounded-lg transition disabled:opacity-50"
          >
            {loading ? "Analyzing..." : "Analyze Resume"}
          </button>
        </form>
      </div>

      {/* Analysis Results */}
      {analysis && (
        <div className="space-y-6">
          {/* Scores */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="bg-gradient-to-br from-blue-900 to-blue-700 rounded-lg p-8 shadow-lg">
              <h3 className="text-gray-300 mb-2">Match Percentage</h3>
              <div className="text-4xl font-bold text-white">
                {analysis.matchPercentage}%
              </div>
              <div className="w-full bg-gray-700 rounded-full h-2 mt-4">
                <div
                  className="bg-green-500 h-2 rounded-full"
                  style={{ width: `${analysis.matchPercentage}%` }}
                />
              </div>
            </div>

            <div className="bg-gradient-to-br from-purple-900 to-purple-700 rounded-lg p-8 shadow-lg">
              <h3 className="text-gray-300 mb-2">ATS Score</h3>
              <div className="text-4xl font-bold text-white">
                {analysis.atsScore}/100
              </div>
              <div className="w-full bg-gray-700 rounded-full h-2 mt-4">
                <div
                  className="bg-yellow-500 h-2 rounded-full"
                  style={{ width: `${analysis.atsScore}%` }}
                />
              </div>
            </div>
          </div>

          {/* Matched Skills */}
          {analysis.matchedSkills?.length > 0 && (
            <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
              <h3 className="text-xl font-bold text-white mb-4">
                ✓ Matched Skills
              </h3>
              <div className="flex flex-wrap gap-2">
                {analysis.matchedSkills.map((skill) => (
                  <span
                    key={skill}
                    className="bg-green-600 text-white px-3 py-1 rounded-full text-sm"
                  >
                    {skill}
                  </span>
                ))}
              </div>
            </div>
          )}

          {/* Missing Skills */}
          {analysis.missingSkills?.length > 0 && (
            <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
              <h3 className="text-xl font-bold text-white mb-4">
                ✗ Missing Skills
              </h3>
              <div className="flex flex-wrap gap-2">
                {analysis.missingSkills.map((skill) => (
                  <span
                    key={skill}
                    className="bg-red-600 text-white px-3 py-1 rounded-full text-sm"
                  >
                    {skill}
                  </span>
                ))}
              </div>
            </div>
          )}

          {/* Suggestions */}
          {analysis.suggestions?.length > 0 && (
            <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
              <h3 className="text-xl font-bold text-white mb-4">
                💡 Suggestions
              </h3>
              <div className="space-y-3">
                {analysis.suggestions.map((suggestion, idx) => (
                  <div key={idx} className="bg-gray-700 rounded-lg p-4">
                    <div className="flex items-start gap-3">
                      <div className="flex-1">
                        <p className="text-gray-300">
                          <span className="font-semibold text-blue-400">
                            [{suggestion.category.toUpperCase()}]
                          </span>{" "}
                          {suggestion.suggestion}
                        </p>
                        <p className="text-sm text-gray-500 mt-1">
                          Impact: {suggestion.impact} | Priority:{" "}
                          {suggestion.priority}/5
                        </p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Keywords */}
          {analysis.keywordAnalysis && (
            <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
              <h3 className="text-xl font-bold text-white mb-4">
                🔑 Keywords Analysis
              </h3>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <p className="text-gray-400 text-sm">Total Job Keywords</p>
                  <p className="text-2xl font-bold text-white">
                    {analysis.keywordAnalysis.totalKeywords}
                  </p>
                </div>
                <div>
                  <p className="text-gray-400 text-sm">Keywords in Resume</p>
                  <p className="text-2xl font-bold text-green-400">
                    {analysis.keywordAnalysis.matchedKeywords?.length || 0}
                  </p>
                </div>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
