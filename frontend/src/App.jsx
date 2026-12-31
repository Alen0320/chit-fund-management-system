import { Navigate, Route, Routes } from "react-router-dom";
import Navbar from "./components/Navbar.jsx";
import Login from "./pages/Login.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import ChitGroups from "./pages/ChitGroups.jsx";
import Members from "./pages/Members.jsx";
import Auctions from "./pages/Auctions.jsx";
import Collections from "./pages/Collections.jsx";
import Enrollments from "./pages/Enrollments.jsx";
import Templates from "./pages/Templates.jsx";
import Payments from "./pages/Payments.jsx";


function Protected({ children }) {
  if (localStorage.getItem("admin") !== "true") {
    return <Navigate to="/login" replace />;
  }
  return (
    <>
      <Navbar />
      <main className="container">{children}</main>
    </>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<Protected><Dashboard /></Protected>} />
      <Route path="/groups" element={<Protected><ChitGroups /></Protected>} />
      <Route path="/members" element={<Protected><Members /></Protected>} />
      <Route path="/enrollments" element={<Protected><Enrollments /></Protected>} />
      <Route path="/auctions" element={<Protected><Auctions /></Protected>} />
      <Route path="/collections" element={<Protected><Collections /></Protected>} />
      <Route path="/templates" element={<Protected><Templates /></Protected>} />
      <Route path="/payments" element={<Protected><Payments /></Protected>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
