import React, { useState, useEffect } from "react";
import axios from "axios";
import "../theme.css";

const PatientDashboard = ({ user, onLogout }) => {
  const [doctors, setDoctors] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [view, setView] = useState("doctors"); // 'doctors' or 'bookings'
  const [selectedDoctor, setSelectedDoctor] = useState(null);
  const [bookingDate, setBookingDate] = useState(
    new Date().toISOString().split("T")[0],
  );
  const [bookedSlots, setBookedSlots] = useState([]);
  const [specializationFilter, setSpecializationFilter] = useState("");
  const [modeFilter, setModeFilter] = useState("All");

  useEffect(() => {
    fetchDoctors();
    fetchBookings();
  }, []);

  const fetchDoctors = async () => {
    try {
      const res = await axios.get("http://localhost:8080/getAllDoctors");
      setDoctors(res.data);
    } catch (e) {
      console.error(e);
    }
  };

  const fetchBookings = async () => {
    try {
      const res = await axios.get(
        `http://localhost:8080/myBookings/${user.id}`,
      );
      setBookings(Array.isArray(res.data) ? res.data : []);
    } catch (e) {
      console.error(e);
    }
  };

  const searchDoctors = async () => {
    try {
      const res = await axios.post("http://localhost:8080/searchFilter", {
        specialization: specializationFilter,
        mode: modeFilter,
        isAvailable: true,
      });
      setDoctors(res.data);
    } catch (e) {
      console.error(e);
      alert("Search failed: " + (e.response?.data || "Unknown error"));
    }
  };

  const resetFilters = async () => {
    setSpecializationFilter("");
    setModeFilter("All");
    fetchDoctors();
  };

  const handleBook = async (slotNumber) => {
    try {
      await axios.post("http://localhost:8080/addSlot", {
        doctorId: selectedDoctor.doctorId,
        patientId: user.id,
        slotDate: bookingDate,
        slotNumber: slotNumber,
      });
      alert("Slot Booked!");
      setSelectedDoctor(null);
      fetchBookings();
    } catch (e) {
      alert("Failed to book: " + (e.response?.data || "Unknown error"));
    }
  };

  const fetchSlots = async (docId, date) => {
    try {
      const res = await axios.get(
        `http://localhost:8080/getSlots?day=${date}&doctorId=${docId}`,
      );
      setBookedSlots(res.data);
    } catch (e) {
      setBookedSlots([]);
    }
  };

  return (
    <div className="container">
      <header className="flex" style={{ marginBottom: "2rem" }}>
        <div>
          <h1 style={{ fontSize: "1.2rem" }}>Welcome, {user.name}</h1>
          <p style={{ color: "var(--text-secondary)", fontSize: "0.9rem" }}>
            Patient Portal
          </p>
        </div>
        <div style={{ display: "flex", gap: "1rem" }}>
          <button className="secondary" onClick={() => setView("doctors")}>
            Doctors
          </button>
          <button className="secondary" onClick={() => setView("bookings")}>
            My Bookings
          </button>
          <button className="secondary" onClick={onLogout}>
            Logout
          </button>
        </div>
      </header>

      {view === "doctors" ? (
        <>
          <div
            className="card"
            style={{ marginBottom: "1.5rem", padding: "1rem" }}
          >
            <h3 style={{ marginBottom: "1rem" }}>
              Filter by mode and specialization
            </h3>
            <div
              className="flex"
              style={{ gap: "1rem", flexWrap: "wrap", alignItems: "center" }}
            >
              <input
                type="text"
                placeholder="Specialization"
                value={specializationFilter}
                onChange={(e) => setSpecializationFilter(e.target.value)}
                style={{ flex: "1 1 220px", minWidth: "220px" }}
              />
              <select
                value={modeFilter}
                onChange={(e) => setModeFilter(e.target.value)}
                style={{ flex: "1 1 160px", minWidth: "160px" }}
              >
                <option value="All">All</option>
                <option value="In-person">In-person</option>
                <option value="Online">Online</option>
              </select>
              <button className="primary" onClick={searchDoctors}>
                Search
              </button>
              <button className="secondary" onClick={resetFilters}>
                Reset
              </button>
            </div>
          </div>
          <h2 style={{ marginBottom: "1rem" }}>Available Doctors</h2>
          <div className="grid">
            {doctors.map((doc) => (
              <div key={doc.doctorId} className="card">
                <h3>{doc.doctorName}</h3>
                <p
                  style={{
                    color: "var(--text-secondary)",
                    marginBottom: "0.5rem",
                  }}
                >
                  {doc.specialization}
                </p>
                <div className="flex" style={{ marginTop: "1rem" }}>
                  <span>₹{doc.pricePerSlot}</span>
                  <button
                    className="primary"
                    onClick={() => {
                      setSelectedDoctor(doc);
                      fetchSlots(doc.doctorId, bookingDate);
                    }}
                  >
                    Book
                  </button>
                </div>
              </div>
            ))}
          </div>
        </>
      ) : (
        <>
          <h2 style={{ marginBottom: "1rem" }}>My Bookings</h2>
          {bookings.length === 0 ? (
            <p>No bookings found.</p>
          ) : (
            <div className="grid">
              {bookings.map((bh) => (
                <div key={bh.appointmentId} className="card">
                  <h3>Doctor ID: {bh.doctorId}</h3>
                  <p>Date: {bh.slotDate}</p>
                  <p>Slot: {bh.slotNumber}:00</p>
                  <p style={{ color: "var(--text-secondary)" }}>
                    Mode: {bh.appointmentMode}
                  </p>
                  <button
                    className="secondary"
                    style={{ marginTop: "1rem" }}
                    onClick={async () => {
                      try {
                        await axios.delete(
                          `http://localhost:8080/cancelSlot/${bh.appointmentId}`,
                        );
                        alert("Booking cancelled successfully");
                        fetchBookings(); // Refresh bookings
                      } catch (error) {
                        alert("Failed to cancel booking");
                      }
                    }}
                  >
                    Cancel Booking
                  </button>
                </div>
              ))}
            </div>
          )}
        </>
      )}

      {selectedDoctor && (
        <div
          style={{
            position: "fixed",
            top: 0,
            left: 0,
            width: "100%",
            height: "100%",
            background: "rgba(0,0,0,0.5)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
        >
          <div className="card" style={{ width: "400px", background: "#fff" }}>
            <h2>Book with {selectedDoctor.doctorName}</h2>
            <input
              type="date"
              value={bookingDate}
              onChange={(e) => {
                setBookingDate(e.target.value);
                fetchSlots(selectedDoctor.doctorId, e.target.value);
              }}
              style={{ marginTop: "1rem" }}
            />
            <div
              style={{
                display: "grid",
                gridTemplateColumns: "repeat(4, 1fr)",
                gap: "0.5rem",
                marginTop: "1rem",
              }}
            >
              {[9, 10, 11, 12, 14, 15, 16, 17].map((slot) => (
                <button
                  key={slot}
                  className={
                    bookedSlots.includes(slot) ? "secondary" : "primary"
                  }
                  disabled={bookedSlots.includes(slot)}
                  onClick={() => handleBook(slot)}
                  style={{ padding: "0.5rem", fontSize: "0.8rem" }}
                >
                  {slot}:00
                </button>
              ))}
            </div>
            <button
              className="secondary"
              style={{ width: "100%", marginTop: "1.5rem" }}
              onClick={() => setSelectedDoctor(null)}
            >
              Cancel
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default PatientDashboard;
