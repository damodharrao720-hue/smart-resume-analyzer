import React, { useState } from "react";
import { resumeService } from "../services/api";
import { Upload } from "lucide-react";

export default function ResumeUpload({ onResumeUploaded }) {
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [dragging, setDragging] = useState(false);

  const handleDragOver = (e) => {
    e.preventDefault();
    setDragging(true);
  };

  const handleDragLeave = () => {
    setDragging(false);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setDragging(false);
    const files = e.dataTransfer.files;
    if (files.length > 0) {
      handleFileSelect(files[0]);
    }
  };

  const handleFileSelect = (selectedFile) => {
    if (!selectedFile.name.match(/\.(pdf|docx)$/i)) {
      setError("Only PDF and DOCX files are allowed");
      return;
    }
    setFile(selectedFile);
    setError("");
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!file) {
      setError("Please select a file");
      return;
    }

    setLoading(true);
    try {
      const response = await resumeService.uploadResume(file);
      onResumeUploaded(response.data);
    } catch (err) {
      setError(err.response?.data?.error || "Error uploading resume");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-gray-800 rounded-lg p-8 shadow-lg">
      <h2 className="text-2xl font-bold text-white mb-6">Upload Your Resume</h2>

      {error && (
        <div className="mb-4 p-4 bg-red-500 text-white rounded-lg">{error}</div>
      )}

      <form onSubmit={handleSubmit} className="space-y-6">
        <div
          onDragOver={handleDragOver}
          onDragLeave={handleDragLeave}
          onDrop={handleDrop}
          className={`border-2 border-dashed rounded-lg p-12 text-center transition ${
            dragging
              ? "border-blue-400 bg-blue-900 bg-opacity-20"
              : "border-gray-600 hover:border-gray-400"
          }`}
        >
          <Upload className="mx-auto mb-4 text-gray-400" size={48} />
          <p className="text-gray-300 mb-2">
            Drag and drop your resume here, or click to select
          </p>
          <p className="text-gray-500 text-sm">
            Supported formats: PDF, DOCX (Max 10MB)
          </p>
          <input
            type="file"
            accept=".pdf,.docx"
            onChange={(e) => handleFileSelect(e.target.files[0])}
            className="hidden"
            id="file-input"
          />
          <label
            htmlFor="file-input"
            className="mt-4 inline-block bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded-lg cursor-pointer transition"
          >
            Select File
          </label>
        </div>

        {file && (
          <div className="bg-gray-700 rounded-lg p-4">
            <p className="text-gray-300">
              📄 Selected: <span className="font-semibold">{file.name}</span>
            </p>
          </div>
        )}

        <button
          type="submit"
          disabled={loading || !file}
          className="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 rounded-lg transition disabled:opacity-50"
        >
          {loading ? "Uploading..." : "Upload Resume"}
        </button>
      </form>
    </div>
  );
}
