// Frontend test configuration
export const testConfig = {
  apiUrl: process.env.VITE_API_BASE_URL || "http://localhost:8080/api",
  testUser: {
    email: "test@example.com",
    password: "Test@12345",
    firstName: "Test",
    lastName: "User",
  },
  testFiles: {
    validPdf: "sample_resume.pdf",
    validDocx: "sample_resume.docx",
    invalidFile: "image.png",
  },
  jobDescription: `
    We are looking for a skilled Software Engineer with:
    - 5+ years of experience in Java/Spring Boot
    - Strong knowledge of React and modern web technologies
    - Experience with MySQL and cloud platforms like AWS
    - Excellent communication skills
    - Leadership experience in agile teams
  `,
};

export const testUsersForPerf = [
  { email: "perftest1@test.com", firstName: "Perf", lastName: "Test1" },
  { email: "perftest2@test.com", firstName: "Perf", lastName: "Test2" },
  { email: "perftest3@test.com", firstName: "Perf", lastName: "Test3" },
];
