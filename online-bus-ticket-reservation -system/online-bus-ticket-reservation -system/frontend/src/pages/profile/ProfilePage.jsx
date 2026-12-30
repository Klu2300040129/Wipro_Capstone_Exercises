// ==========================================
// PASSENGER PROFILE & SAVED TRAVELLERS PAGE
// ==========================================
import React, { useEffect, useState } from "react";
import * as ps from "../../services/passengerService.js";
import * as ac from "../../services/apiClient.js";
import * as ctx from "../../context/authContext.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";

// Manages passenger address (One-to-One) and saved co-travellers (One-to-Many)
export function ProfilePage() {
    var auth = ctx.useAuth();

    var profState = useState(null);
    var profile = profState[0];
    var setProfile = profState[1];

    var formState = useState({
        fullName: auth.user ? auth.user.fullName : "",
        email: auth.user ? auth.user.email : "",
        phone: auth.user && auth.user.phone ? auth.user.phone : "",
        gender: "MALE",
        street: "",
        city: "Vijayawada",
        state: "Andhra Pradesh",
        postalCode: "520010"
    });
    var form = formState[0];
    var setForm = formState[1];

    var travState = useState({ travellerName: "", age: 25, gender: "FEMALE", seatPreference: "WINDOW_SEAT" });
    var traveller = travState[0];
    var setTraveller = travState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var msgState = useState("");
    var successMsg = msgState[0];
    var setSuccessMsg = msgState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    async function loadProfile() {
        setLoading(true);
        setErrorMsg("");
        try {
            var res = await ps.fetchMyProfile(auth.user ? auth.user.email : "");
            var data = res.data;
            setProfile(data);
            setForm({
                fullName: data.fullName || "",
                email: data.email || "",
                phone: data.phone || "",
                gender: data.gender || "MALE",
                street: data.address ? data.address.street : "",
                city: data.address ? data.address.city : "Vijayawada",
                state: data.address ? data.address.state : "Andhra Pradesh",
                postalCode: data.address ? data.address.postalCode : "520010"
            });
        } catch (err) {
            setProfile(null);
        } finally {
            setLoading(false);
        }
    }

    function triggerLoad() {
        loadProfile();
    }

    useEffect(triggerLoad, []);

    function handleFormChange(event) {
        var copy = Object.assign({}, form);
        copy[event.target.name] = event.target.value;
        setForm(copy);
    }

    function handleTravellerChange(event) {
        var copy = Object.assign({}, traveller);
        copy[event.target.name] = event.target.name === "age" ? Number(event.target.value) : event.target.value;
        setTraveller(copy);
    }

    async function handleSaveProfile(event) {
        event.preventDefault();
        setSuccessMsg("");
        setErrorMsg("");
        try {
            var res = profile
                ? await ps.updatePassengerProfile(profile.id, form)
                : await ps.createPassengerProfile(form);
            setProfile(res.data);
            setSuccessMsg("Passenger profile saved successfully.");
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Unable to save profile."));
        }
    }

    async function handleAddTraveller(event) {
        event.preventDefault();
        if (!profile) {
            setErrorMsg("Please save your profile first.");
            return;
        }
        try {
            var res = await ps.addSavedTraveller(profile.id, traveller);
            setProfile(res.data);
            setTraveller({ travellerName: "", age: 25, gender: "FEMALE", seatPreference: "WINDOW_SEAT" });
            setSuccessMsg("Saved traveller added.");
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Failed to add traveller."));
        }
    }

    async function handleRemoveTraveller(travellerId) {
        if (!profile) {
            return;
        }
        try {
            var res = await ps.removeSavedTraveller(profile.id, travellerId);
            setProfile(res.data);
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Failed to remove traveller."));
        }
    }

    function renderTravellerRow(item) {
        function handleRemove() {
            handleRemoveTraveller(item.id);
        }

        return (
            <tr key={item.id}>
                <td>{item.travellerName}</td>
                <td>{item.age}</td>
                <td>{item.gender}</td>
                <td>{item.seatPreference || "ANY"}</td>
                <td>
                    <button type="button" className="btn btn-danger btn-sm" onClick={handleRemove}>Remove</button>
                </td>
            </tr>
        );
    }

    if (loading) {
        return <ls.LoadingSpinner message="Loading passenger profile..." />;
    }

    return (
        <div className="container page-section">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Passenger Profile</h1>
                    <p className="page-subtitle">Manage contact details, address, and frequent co-travellers</p>
                </div>
            </div>

            {successMsg ? <div className="banner-success">{successMsg}</div> : null}
            <eb.ErrorBanner message={errorMsg} />

            <div className="booking-grid">
                <form className="card" style={{ padding: "22px", display: "flex", flexDirection: "column", gap: "12px" }} onSubmit={handleSaveProfile}>
                    <h3 style={{ fontSize: "1.05rem", fontWeight: 700 }}>Profile &amp; Address</h3>
                    <div className="field-group">
                        <label htmlFor="prof-name">Full Name</label>
                        <input id="prof-name" name="fullName" className="field-input" value={form.fullName} onChange={handleFormChange} required />
                    </div>
                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px" }}>
                        <div className="field-group">
                            <label htmlFor="prof-phone">Phone</label>
                            <input id="prof-phone" name="phone" className="field-input" value={form.phone} onChange={handleFormChange} required />
                        </div>
                        <div className="field-group">
                            <label htmlFor="prof-gender">Gender</label>
                            <select id="prof-gender" name="gender" className="field-input" value={form.gender} onChange={handleFormChange}>
                                <option value="MALE">Male</option>
                                <option value="FEMALE">Female</option>
                                <option value="OTHER">Other</option>
                            </select>
                        </div>
                    </div>
                    <div className="field-group">
                        <label htmlFor="prof-street">Street Address</label>
                        <input id="prof-street" name="street" className="field-input" value={form.street} onChange={handleFormChange} />
                    </div>
                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr 0.8fr", gap: "10px" }}>
                        <input name="city" placeholder="City" className="field-input" value={form.city} onChange={handleFormChange} />
                        <input name="state" placeholder="State" className="field-input" value={form.state} onChange={handleFormChange} />
                        <input name="postalCode" placeholder="PIN" className="field-input" value={form.postalCode} onChange={handleFormChange} />
                    </div>
                    <button type="submit" className="btn btn-primary">Save Profile</button>
                </form>

                <div className="card" style={{ padding: "22px" }}>
                    <h3 style={{ fontSize: "1.05rem", fontWeight: 700, marginBottom: "12px" }}>Saved Co-Travellers</h3>
                    <form onSubmit={handleAddTraveller} style={{ display: "grid", gridTemplateColumns: "1.4fr 0.6fr 0.9fr auto", gap: "8px", marginBottom: "16px" }}>
                        <input name="travellerName" placeholder="Name" className="field-input" value={traveller.travellerName} onChange={handleTravellerChange} required />
                        <input name="age" type="number" min="1" max="120" className="field-input" value={traveller.age} onChange={handleTravellerChange} required />
                        <select name="gender" className="field-input" value={traveller.gender} onChange={handleTravellerChange}>
                            <option value="FEMALE">Female</option>
                            <option value="MALE">Male</option>
                            <option value="OTHER">Other</option>
                        </select>
                        <button type="submit" className="btn btn-primary btn-sm">Add</button>
                    </form>

                    {profile && profile.savedTravellers && profile.savedTravellers.length > 0 ? (
                        <div className="data-table-wrap">
                            <table className="data-table">
                                <thead>
                                    <tr>
                                        <th>Name</th>
                                        <th>Age</th>
                                        <th>Gender</th>
                                        <th>Preference</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>{profile.savedTravellers.map(renderTravellerRow)}</tbody>
                            </table>
                        </div>
                    ) : (
                        <p style={{ color: "var(--text-muted)", fontSize: "0.88rem" }}>No saved co-travellers yet.</p>
                    )}
                </div>
            </div>
        </div>
    );
}
