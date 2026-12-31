import { NavLink, useNavigate } from "react-router-dom";

export default function Navbar() {
  const navigate = useNavigate();

  function handleLogout() {
    localStorage.removeItem("admin");
    navigate("/login");
  }

  return (
    <header className="navbar">
      <h2 className="brand">Chit Fund Manager</h2>
      <nav>
        <NavLink to="/" end>Dashboard</NavLink>
        <NavLink to="/groups">Chit Groups</NavLink>
        <NavLink to="/members">Members</NavLink>
        <NavLink to="/enrollments">Enrollment</NavLink>
        <NavLink to="/auctions">Auctions</NavLink>
        <NavLink to="/collections">Collections</NavLink>
        <NavLink to="/templates">Templates</NavLink>
        <NavLink to="/payments">Payments</NavLink>
      </nav>
      <button className="btn btn-light" onClick={handleLogout}>Logout</button>
    </header>
  );
}
