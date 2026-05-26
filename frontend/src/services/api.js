import axios from "axios";

const API_BASE_URL = "http://localhost:8080/api";

const api = axios.create({
  baseURL: API_BASE_URL,
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("authToken");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error),
);

export const authService = {
  login: (email, password) => api.post("/auth/login", { email, password }),
  signup: (email, password, firstName, lastName) =>
    api.post("/auth/signup", { email, password, firstName, lastName }),
  logout: () => api.post("/auth/logout"),
};

export const resumeService = {
  uploadResume: (file) => {
    const formData = new FormData();
    formData.append("file", file);
    return api.post("/resumes/upload", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
  },
  analyzeResume: (resumeId, jobDescription) =>
    api.post("/resumes/analyze", { resumeId, jobDescription }),
  getResumeHistory: () => api.get("/resumes/history"),
  getResumeDetails: (resumeId) => api.get(`/resumes/${resumeId}`),
  getRateLimitRemaining: () => api.get("/resumes/rate-limit/remaining"),
};

export default api;
