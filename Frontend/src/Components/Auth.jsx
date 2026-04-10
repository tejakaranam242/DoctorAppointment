import React, { useState } from "react";
import axios from "axios";
import "../theme.css";

const Auth = ({ onLogin }) => {
  const [isLogin, setIsLogin] = useState(true);
  const [role, setRole] = useState("PATIENT"); // PATIENT or DOCTOR
  const [formData, setFormData] = useState({
    email: "",
    password: "",
    name: "",
    specialization: "",
    pricePerSlot: "",
    availabilityMode: "In-person",
    contactMode: "Email",
  });

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleAuth = async (e) => {
    e.preventDefault();
    try {
      if (isLogin) {
        const response = await axios.post("http://localhost:8080/auth/login", {
          email: formData.email,
          password: formData.password,
        });
        localStorage.setItem("user", JSON.stringify(response.data));
        onLogin(response.data);
      } else {
        const url =
          role === "PATIENT"
            ? "http://localhost:8080/auth/addPatient"
            : "http://localhost:8080/auth/addDoctor";
        const data =
          role === "PATIENT"
            ? {
                patientName: formData.name,
                patientEmail: formData.email,
                password: formData.password,
              }
            : {
                doctorName: formData.name,
                doctorEmail: formData.email,
                password: formData.password,
                specialization: formData.specialization,
                pricePerSlot: formData.pricePerSlot,
                availabilityMode: formData.availabilityMode,
                contactMode: formData.contactMode,
              };
        await axios.post(url, data);
        alert("Registration successful! Please login.");
        setIsLogin(true);
      }
    } catch (error) {
      alert("Error: " + (error.response?.data || "Something went wrong"));
    }
  };

  return (
    <div
      className="container"
      style={{ maxWidth: "400px", marginTop: "100px" }}
    >
      <div className="card">
        <h2 style={{ marginBottom: "1.5rem", textAlign: "center" }}>
          {isLogin
            ? "Sign In"
            : `Register as ${role === "PATIENT" ? "Patient" : "Doctor"}`}
        </h2>

        {!isLogin && (
          <div style={{ display: "flex", gap: "1rem", marginBottom: "1.5rem" }}>
            <button
              className={role === "PATIENT" ? "primary" : "secondary"}
              style={{ flex: 1 }}
              onClick={() => setRole("PATIENT")}
            >
              Patient
            </button>
            <button
              className={role === "DOCTOR" ? "primary" : "secondary"}
              style={{ flex: 1 }}
              onClick={() => setRole("DOCTOR")}
            >
              Doctor
            </button>
          </div>
        )}

        <form onSubmit={handleAuth}>
          {!isLogin && (
            <input
              name="name"
              placeholder="Full Name"
              onChange={handleChange}
              required
            />
          )}
          <input
            name="email"
            type="email"
            placeholder="Email Address"
            onChange={handleChange}
            required
          />
          <input
            name="password"
            type="password"
            placeholder="Password"
            onChange={handleChange}
            required
          />

          {!isLogin && role === "DOCTOR" && (
            <>
              <input
                name="specialization"
                placeholder="Specialization"
                onChange={handleChange}
                required
              />
              <input
                name="pricePerSlot"
                type="number"
                placeholder="Price Per Slot"
                onChange={handleChange}
                required
              />
              <select name="availabilityMode" onChange={handleChange}>
                <option value="In-person">In-person</option>
                <option value="Online">Online</option>
              </select>
            </>
          )}

          <button type="submit" className="primary" style={{ width: "100%" }}>
            {isLogin ? "Sign In" : "Register"}
          </button>
        </form>

        <p
          style={{
            textAlign: "center",
            marginTop: "1.5rem",
            color: "var(--text-secondary)",
            fontSize: "0.9rem",
          }}
        >
          {isLogin ? "Don't have an account? " : "Already have an account? "}
          <span
            style={{
              color: "var(--accent)",
              cursor: "pointer",
              fontWeight: 600,
            }}
            onClick={() => setIsLogin(!isLogin)}
          >
            {isLogin ? "Register" : "Sign In"}
          </span>
        </p>
      </div>
    </div>
  );
};

export default Auth;
