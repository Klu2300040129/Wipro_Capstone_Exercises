// ==========================================
// OPERATOR FLEET & SCHEDULE DASHBOARD PAGE
// ==========================================
import React, { useEffect, useState } from "react";
import * as bs from "../../services/busService.js";
import * as rs from "../../services/routeService.js";
import * as ac from "../../services/apiClient.js";
import * as eb from "../../components/common/ErrorBanner.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as fd from "../../utils/formatDate.js";
import * as fc from "../../utils/formatCurrency.js";

// Lets OPERATOR/ADMIN manage buses and create new scheduled trips
export function OperatorDashboardPage() {
    var busesState = useState([]);
    var buses = busesState[0];
    var setBuses = busesState[1];

    var opsState = useState([]);
    var operators = opsState[0];
    var setOperators = opsState[1];

    var routesState = useState([]);
    var routes = routesState[0];
    var setRoutes = routesState[1];

    var schedState = useState([]);
    var schedules = schedState[0];
    var setSchedules = schedState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    var msgState = useState("");
    var successMsg = msgState[0];
    var setSuccessMsg = msgState[1];

    var busFormState = useState({
        busNumber: "",
        busName: "",
        busType: "AC SLEEPER",
        totalSeats: 30,
        operatorId: 1
    });
    var busForm = busFormState[0];
    var setBusForm = busFormState[1];

    var schedFormState = useState({
        routeId: 1,
        busId: 1,
        travelDate: fd.getTodayIsoDate(),
        departureTime: "21:00",
        arrivalTime: "02:30",
        fare: 950
    });
    var schedForm = schedFormState[0];
    var setSchedForm = schedFormState[1];

    async function loadAll() {
        setLoading(true);
        setErrorMsg("");
        try {
            var busRes = await bs.fetchBuses({ size: 50 });
            var opRes = await bs.fetchOperators();
            var routeRes = await rs.fetchRoutes();
            var schRes = await rs.fetchAllSchedules();
            setBuses(busRes.data && busRes.data.content ? busRes.data.content : []);
            setOperators(opRes.data || []);
            setRoutes(routeRes.data || []);
            setSchedules(schRes.data || []);
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Unable to load operator fleet data."));
        } finally {
            setLoading(false);
        }
    }

    function triggerLoad() {
        loadAll();
    }

    useEffect(triggerLoad, []);

    function handleBusInput(event) {
        var copy = Object.assign({}, busForm);
        copy[event.target.name] = event.target.name === "totalSeats" || event.target.name === "operatorId"
            ? Number(event.target.value)
            : event.target.value;
        setBusForm(copy);
    }

    function handleSchedInput(event) {
        var copy = Object.assign({}, schedForm);
        copy[event.target.name] = event.target.name === "routeId" || event.target.name === "busId" || event.target.name === "fare"
            ? Number(event.target.value)
            : event.target.value;
        setSchedForm(copy);
    }

    async function handleAddBus(event) {
        event.preventDefault();
        setSuccessMsg("");
        setErrorMsg("");
        try {
            await bs.createBus(busForm);
            setSuccessMsg("Bus added and seat layout auto-generated!");
            setBusForm({ busNumber: "", busName: "", busType: "AC SLEEPER", totalSeats: 30, operatorId: busForm.operatorId });
            loadAll();
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Failed to add bus."));
        }
    }

    async function handleAddSchedule(event) {
        event.preventDefault();
        setSuccessMsg("");
        setErrorMsg("");
        try {
            await rs.createSchedule(schedForm);
            setSuccessMsg("New bus schedule published!");
            loadAll();
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Failed to create schedule."));
        }
    }

    function renderOperatorOption(op) {
        return <option key={op.id} value={op.id}>{op.name}</option>;
    }

    function renderRouteOption(route) {
        return <option key={route.id} value={route.id}>{route.sourceCity} &rarr; {route.destinationCity}</option>;
    }

    function renderBusOption(bus) {
        return <option key={bus.id} value={bus.id}>{bus.busName} ({bus.busNumber})</option>;
    }

    function renderBusRow(bus) {
        return (
            <tr key={bus.id}>
                <td><strong>{bus.busNumber}</strong></td>
                <td>{bus.busName}</td>
                <td>{bus.operator ? bus.operator.name : "-"}</td>
                <td>{bus.busType}</td>
                <td>{bus.totalSeats}</td>
            </tr>
        );
    }

    function renderScheduleRow(sch) {
        return (
            <tr key={sch.id}>
                <td>{sch.route ? sch.route.sourceCity + " -> " + sch.route.destinationCity : "-"}</td>
                <td>{sch.busName}</td>
                <td>{sch.travelDate}</td>
                <td>{String(sch.departureTime).slice(0, 5)}</td>
                <td>{fc.formatCurrency(sch.fare)}</td>
                <td>{sch.availableSeats} / {sch.totalSeats}</td>
            </tr>
        );
    }

    if (loading) {
        return <ls.LoadingSpinner message="Loading fleet & schedules..." />;
    }

    return (
        <div className="container page-section">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Operator Fleet Dashboard</h1>
                    <p className="page-subtitle">Add buses, generate seat layouts, and publish trip schedules</p>
                </div>
            </div>

            {successMsg ? <div className="banner-success">{successMsg}</div> : null}
            <eb.ErrorBanner message={errorMsg} />

            <div className="booking-grid" style={{ marginBottom: "24px" }}>
                <form className="card" style={{ padding: "20px", display: "flex", flexDirection: "column", gap: "10px" }} onSubmit={handleAddBus}>
                    <h3 style={{ fontSize: "1.02rem", fontWeight: 700 }}>Register New Bus</h3>
                    <input name="busNumber" className="field-input" placeholder="Bus Number (e.g. AP16TX9999)" value={busForm.busNumber} onChange={handleBusInput} required />
                    <input name="busName" className="field-input" placeholder="Bus Name (e.g. Volvo Luxury)" value={busForm.busName} onChange={handleBusInput} required />
                    <div style={{ display: "grid", gridTemplateColumns: "1fr 0.7fr", gap: "8px" }}>
                        <select name="busType" className="field-input" value={busForm.busType} onChange={handleBusInput}>
                            <option value="AC SLEEPER">AC SLEEPER</option>
                            <option value="AC SEMI-SLEEPER">AC SEMI-SLEEPER</option>
                            <option value="AC SEATER">AC SEATER</option>
                        </select>
                        <input name="totalSeats" type="number" min="12" max="60" className="field-input" value={busForm.totalSeats} onChange={handleBusInput} required />
                    </div>
                    <select name="operatorId" className="field-input" value={busForm.operatorId} onChange={handleBusInput}>
                        {operators.map(renderOperatorOption)}
                    </select>
                    <button type="submit" className="btn btn-primary">Add Bus</button>
                </form>

                <form className="card" style={{ padding: "20px", display: "flex", flexDirection: "column", gap: "10px" }} onSubmit={handleAddSchedule}>
                    <h3 style={{ fontSize: "1.02rem", fontWeight: 700 }}>Publish New Schedule</h3>
                    <select name="routeId" className="field-input" value={schedForm.routeId} onChange={handleSchedInput}>
                        {routes.map(renderRouteOption)}
                    </select>
                    <select name="busId" className="field-input" value={schedForm.busId} onChange={handleSchedInput}>
                        {buses.map(renderBusOption)}
                    </select>
                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr 1fr", gap: "8px" }}>
                        <input name="travelDate" type="date" className="field-input" value={schedForm.travelDate} onChange={handleSchedInput} required />
                        <input name="departureTime" type="time" className="field-input" value={schedForm.departureTime} onChange={handleSchedInput} required />
                        <input name="arrivalTime" type="time" className="field-input" value={schedForm.arrivalTime} onChange={handleSchedInput} required />
                    </div>
                    <input name="fare" type="number" min="100" className="field-input" placeholder="Fare (INR)" value={schedForm.fare} onChange={handleSchedInput} required />
                    <button type="submit" className="btn btn-primary">Create Schedule</button>
                </form>
            </div>

            <div className="card data-table-wrap" style={{ marginBottom: "20px" }}>
                <div style={{ padding: "14px 16px", fontWeight: 700 }}>Active Fleet ({buses.length})</div>
                <table className="data-table">
                    <thead>
                        <tr><th>Number</th><th>Name</th><th>Operator</th><th>Type</th><th>Seats</th></tr>
                    </thead>
                    <tbody>{buses.map(renderBusRow)}</tbody>
                </table>
            </div>

            <div className="card data-table-wrap">
                <div style={{ padding: "14px 16px", fontWeight: 700 }}>Recent Schedules ({schedules.length})</div>
                <table className="data-table">
                    <thead>
                        <tr><th>Route</th><th>Bus</th><th>Date</th><th>Dep</th><th>Fare</th><th>Availability</th></tr>
                    </thead>
                    <tbody>{schedules.slice(0, 15).map(renderScheduleRow)}</tbody>
                </table>
            </div>
        </div>
    );
}
