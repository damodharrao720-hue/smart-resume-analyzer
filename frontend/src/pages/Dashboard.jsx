import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import { resumeService } from "../services/api";
import { Upload, LogOut, History } from "lucide-react";
import ResumeUpload from "../components/ResumeUpload";
import ResumeHistory from "../components/ResumeHistory";
import ResumeAnalysis from "../components/ResumeAnalysis";
import { useNavigate } from "react-router-dom";

export default function Dashboard() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState("upload");
  const [uploadedResume, setUploadedResume] = useState(null);
  const [selectedResume, setSelectedResume] = useState(null);

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  const handleResumeUploaded = (resume) => {
    setUploadedResume(resume);
    setActiveTab("analysis");
  };

  const handleSelectResume = (resume) => {
    setSelectedResume(resume);
    setActiveTab("analysis");
  };

  return (
    <div className="min-h-screen bg-gray-900">
      {/* Header */}
      <header className="bg-gray-800 border-b border-gray-700">
        <div className="max-w-7xl mx-auto px-4 py-6 flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-white">Resume Analyzer</h1>
            <p className="text-gray-400">Welcome, {user?.firstName}!</p>
          </div>
          <button
            onClick={handleLogout}
            className="flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg transition"
          >
            <LogOut size={20} />
            Logout
          </button>
        </div>
      </header>

      {/* Navigation Tabs */}
      <div className="bg-gray-800 border-b border-gray-700">
        <div className="max-w-7xl mx-auto px-4">
          <div className="flex space-x-1">
            <button
              onClick={() => setActiveTab("upload")}
              className={`flex items-center gap-2 px-4 py-4 border-b-2 transition ${
                activeTab === "upload"
                  ? "border-blue-500 text-blue-400"
                  : "border-transparent text-gray-400 hover:text-gray-300"
              }`}
            >
              <Upload size={20} />
              Upload Resume
            </button>
            <button
              onClick={() => setActiveTab("history")}
              className={`flex items-center gap-2 px-4 py-4 border-b-2 transition ${
                activeTab === "history"
                  ? "border-blue-500 text-blue-400"
                  : "border-transparent text-gray-400 hover:text-gray-300"
              }`}
            >
              <History size={20} />
              History
            </button>
          </div>
        </div>
      </div>

      {/* Content */}
      <main className="max-w-7xl mx-auto px-4 py-8">
        {activeTab === "upload" && (
          <ResumeUpload onResumeUploaded={handleResumeUploaded} />
        )}
        {activeTab === "history" && (
          <ResumeHistory onSelectResume={handleSelectResume} />
        )}
        {activeTab === "analysis" && (uploadedResume || selectedResume) && (
          <ResumeAnalysis resume={uploadedResume || selectedResume} />
        )}
      </main>
    </div>
  );
}
