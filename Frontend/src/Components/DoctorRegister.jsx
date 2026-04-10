import { useState } from "react";
import axios from "axios";
import "./PatientRegister.css"; // Reuse the CSS

function DoctorRegister() {
  const [formData, setFormData] = useState({
    doctorName: "",
    doctorEmail: "",
    password: "",
    specialization: "",
    pricePerSlot: "",
    availabilityMode: "In-person",
    contactMode: "Email",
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
        "http://localhost:8080/auth/addDoctor",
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
        <h2>Doctor Register</h2>

        <input
          type="text"
          name="doctorName"
          placeholder="Full Name"
          value={formData.doctorName}
          onChange={handleChange}
          required
        />

        <input
          type="email"
          name="doctorEmail"
          placeholder="Email"
          value={formData.doctorEmail}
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

        <input
          type="text"
          name="specialization"
          placeholder="Specialization"
          value={formData.specialization}
          onChange={handleChange}
          required
        />

        <input
          type="number"
          name="pricePerSlot"
          placeholder="Price Per Slot"
          value={formData.pricePerSlot}
          onChange={handleChange}
          required
        />

        <select
          name="availabilityMode"
          value={formData.availabilityMode}
          onChange={handleChange}
        >
          <option value="In-person">In-person</option>
          <option value="Online">Online</option>
        </select>

        <select
          name="contactMode"
          value={formData.contactMode}
          onChange={handleChange}
        >
          <option value="Email">Email</option>
          <option value="Phone">Phone</option>
        </select>

        <button type="submit">Register</button>
      </form>
    </div>
  );
}

export default DoctorRegister;
