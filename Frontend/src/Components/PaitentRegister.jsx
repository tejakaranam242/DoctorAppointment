import { useState } from "react";
import axios from "axios";
import "./PatientRegister.css";

function PatientRegister() {
  const [formData, setFormData] = useState({
    patientName: "",
    patientEmail: "",
    password: "",
  });

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const response = await axios.post(
        "http://localhost:8080/auth/addPatient",
        formData,
      );
      alert("Registration Successful ✅");
      console.log(response.data);
    } catch (error) {
      alert(
        "Registration Failed ❌: " +
          (error.response?.data || "Something went wrong"),
      );
    }
  };

  return (
    <div className="register-container">
      <form className="register-form" onSubmit={handleSubmit}>
        <h2>Patient Register</h2>

        <input
          type="text"
          name="patientName"
          placeholder="Full Name"
          value={formData.patientName}
          onChange={handleChange}
          required
        />

        <input
          type="email"
          name="patientEmail"
          placeholder="Email"
          value={formData.patientEmail}
          onChange={handleChange}
          required
        />

        <input
          type="password"
          name="password"
          placeholder="Password"
          value={formData.password}
          onChange={handleChange}
          required
        />

        <button type="submit">Register</button>
      </form>
    </div>
  );
}

export default PatientRegister;
