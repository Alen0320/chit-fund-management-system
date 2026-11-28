import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080/api",
});

// Pulls the message our Spring Boot exception handler sends back.
export function getErrorMessage(error) {
  if (error.response && error.response.data && error.response.data.message) {
    return error.response.data.message;
  }
  if (error.request) {
    return "Cannot reach the server. Is the Spring Boot backend running?";
  }
  return "Something went wrong. Please try again.";
}

export function money(value) {
  if (value === null || value === undefined) return "-";
  return "₹" + Number(value).toLocaleString("en-IN");
}

export default api;
