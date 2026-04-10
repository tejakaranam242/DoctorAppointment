import React, { useState, useEffect } from "react";
import Auth from "./Components/Auth";
import PatientDashboard from "./Components/PatientDashboard";
import DoctorDashboard from "./Components/DoctorDashboard";
import "./theme.css";

function App() {
  const [user, setUser] = useState(null);

  useEffect(() => {
    const savedUser = localStorage.getItem("user");
    if (savedUser) {
      setUser(JSON.parse(savedUser));
    }
  }, []);

  const handleLogin = (userData) => {
    setUser(userData);
  };

  const handleLogout = () => {
    localStorage.removeItem("user");
    setUser(null);
  };

  if (!user) {
    return <Auth onLogin={handleLogin} />;
  }

  return (
    <div>
      {user.role === "PATIENT" ? (
        <PatientDashboard user={user} onLogout={handleLogout} />
      ) : (
        <DoctorDashboard user={user} onLogout={handleLogout} />
      )}
    </div>
  );
}

export default App;
