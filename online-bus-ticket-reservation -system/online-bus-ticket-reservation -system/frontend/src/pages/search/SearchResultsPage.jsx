// ==========================================
// BUS SEARCH RESULTS PAGE WITH FILTERS & SORTING
// ==========================================
import React, { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import * as rs from "../../services/routeService.js";
import * as ac from "../../services/apiClient.js";
import * as sw from "../../components/bus/SearchWidget.jsx";
import * as br from "../../components/bus/BusResultCard.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";
import * as fd from "../../utils/formatDate.js";

// Fetches and filters bus schedules matching source, destination, and date
export function SearchResultsPage() {
    var searchParamsHook = useSearchParams();
    var searchParams = searchParamsHook[0];
    var navigate = useNavigate();

    var source = searchParams.get("source") || "Vijayawada";
    var destination = searchParams.get("destination") || "Hyderabad";
    var date = searchParams.get("date") || fd.getTodayIsoDate();

    var listState = useState([]);
    var schedules = listState[0];
    var setSchedules = listState[1];

    var typeFilterState = useState("ALL");
    var busTypeFilter = typeFilterState[0];
    var setBusTypeFilter = typeFilterState[1];

    var sortState = useState("fareAsc");
    var sortBy = sortState[0];
    var setSortBy = sortState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    function loadResults() {
        var cancelled = false;
        async function fetchData() {
            setLoading(true);
            setErrorMsg("");
            try {
                var res = await rs.searchSchedules(source, destination, date);
                if (!cancelled) {
                    setSchedules(res.data || []);
                }
            } catch (err) {
                if (!cancelled) {
                    setErrorMsg(ac.extractApiError(err, "Unable to search buses. Check that Route Service is running."));
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }
        fetchData();
        function cleanup() {
            cancelled = true;
        }
        return cleanup;
    }

    useEffect(loadResults, [source, destination, date]);

    function handleSearchAgain(nextSource, nextDest, nextDate) {
        var params = new URLSearchParams({
            source: nextSource,
            destination: nextDest,
            date: nextDate
        });
        navigate("/search?" + params.toString());
    }

    function handleSelectSchedule(schedule) {
        navigate("/booking/" + schedule.id, { state: { schedule: schedule } });
    }

    function matchesTypeFilter(schedule) {
        if (busTypeFilter === "ALL") {
            return true;
        }
        return String(schedule.busType || "").toUpperCase().indexOf(busTypeFilter) !== -1;
    }

    function sortSchedules(a, b) {
        if (sortBy === "fareAsc") {
            return Number(a.fare) - Number(b.fare);
        }
        if (sortBy === "fareDesc") {
            return Number(b.fare) - Number(a.fare);
        }
        if (sortBy === "seatsDesc") {
            return Number(b.availableSeats) - Number(a.availableSeats);
        }
        return String(a.departureTime).localeCompare(String(b.departureTime));
    }

    var filtered = schedules.filter(matchesTypeFilter).sort(sortSchedules);

    function handleTypeChange(event) {
        setBusTypeFilter(event.target.value);
    }

    function handleSortChange(event) {
        setSortBy(event.target.value);
    }

    function renderScheduleCard(schedule) {
        return <br.BusResultCard key={schedule.id} schedule={schedule} onSelect={handleSelectSchedule} />;
    }

    return (
        <div className="container page-section">
            <div style={{ marginBottom: "24px" }}>
                <sw.SearchWidget
                    initialSource={source}
                    initialDestination={destination}
                    initialDate={date}
                    onSearch={handleSearchAgain}
                />
            </div>

            <div className="page-header">
                <div>
                    <h1 className="page-title">{source} &rarr; {destination}</h1>
                    <p className="page-subtitle">{filtered.length} buses found for {date}</p>
                </div>
            </div>

            <eb.ErrorBanner message={errorMsg} />

            <div className="results-layout">
                <aside className="card filter-panel">
                    <h3 style={{ fontSize: "0.96rem", fontWeight: 700, marginBottom: "14px" }}>Filter &amp; Sort</h3>
                    <div className="field-group" style={{ marginBottom: "14px" }}>
                        <label htmlFor="filter-bus-type">Bus Type</label>
                        <select id="filter-bus-type" className="field-input" value={busTypeFilter} onChange={handleTypeChange}>
                            <option value="ALL">All Types</option>
                            <option value="SLEEPER">Sleeper</option>
                            <option value="SEMI-SLEEPER">Semi-Sleeper</option>
                            <option value="SEATER">Seater</option>
                        </select>
                    </div>
                    <div className="field-group">
                        <label htmlFor="filter-sort">Sort Results By</label>
                        <select id="filter-sort" className="field-input" value={sortBy} onChange={handleSortChange}>
                            <option value="fareAsc">Fare: Low to High</option>
                            <option value="fareDesc">Fare: High to Low</option>
                            <option value="departure">Departure Time</option>
                            <option value="seatsDesc">Seats Available</option>
                        </select>
                    </div>
                </aside>

                <div>
                    {loading ? (
                        <ls.LoadingSpinner message="Searching available buses..." />
                    ) : filtered.length === 0 ? (
                        <div className="card empty-state">
                            <h3>No buses matched your filters</h3>
                            <p style={{ marginTop: "6px" }}>Try resetting the bus type filter or selecting another route.</p>
                        </div>
                    ) : (
                        <div className="bus-list">{filtered.map(renderScheduleCard)}</div>
                    )}
                </div>
            </div>
        </div>
    );
}
