// ==========================================
// BUS SEARCH WIDGET COMPONENT
// Controlled form with swap cities & validation
// ==========================================
import React, { useRef, useState } from "react";
import { ArrowLeftRight, Search } from "lucide-react";
import * as fd from "../../utils/formatDate.js";

// Reusable search form for finding buses between cities on a date
export function SearchWidget(props) {
    var sourceState = useState(props.initialSource || "Vijayawada");
    var source = sourceState[0];
    var setSource = sourceState[1];

    var destState = useState(props.initialDestination || "Hyderabad");
    var destination = destState[0];
    var setDestination = destState[1];

    var dateState = useState(props.initialDate || fd.getTodayIsoDate());
    var travelDate = dateState[0];
    var setTravelDate = dateState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    var sourceInputRef = useRef(null);

    function handleSourceChange(event) {
        setSource(event.target.value);
        setErrorMsg("");
    }

    function handleDestinationChange(event) {
        setDestination(event.target.value);
        setErrorMsg("");
    }

    function handleDateChange(event) {
        setTravelDate(event.target.value);
    }

    function handleSwapCities() {
        var prevSource = source;
        setSource(destination);
        setDestination(prevSource);
        if (sourceInputRef.current) {
            sourceInputRef.current.focus();
        }
    }

    function handleSubmit(event) {
        event.preventDefault();
        if (!source.trim() || !destination.trim()) {
            setErrorMsg("Please enter both source and destination cities.");
            return;
        }
        if (source.trim().toLowerCase() === destination.trim().toLowerCase()) {
            setErrorMsg("Source and destination cities must be different.");
            return;
        }
        if (props.onSearch) {
            props.onSearch(source.trim(), destination.trim(), travelDate);
        }
    }

    var cityList = props.cities || [
        "Vijayawada",
        "Hyderabad",
        "Visakhapatnam",
        "Bengaluru",
        "Tirupati",
        "Guntur",
        "Chennai"
    ];

    function renderCityOption(city) {
        return <option key={city} value={city} />;
    }

    return (
        <div>
            <form className="search-box" onSubmit={handleSubmit}>
                <div className="field-group">
                    <label htmlFor="search-source">From City</label>
                    <input
                        id="search-source"
                        ref={sourceInputRef}
                        list="bus-cities-list"
                        className="field-input"
                        placeholder="e.g. Vijayawada"
                        value={source}
                        onChange={handleSourceChange}
                    />
                </div>

                <button
                    type="button"
                    className="swap-btn"
                    title="Swap source and destination"
                    onClick={handleSwapCities}
                >
                    <ArrowLeftRight size={16} />
                </button>

                <div className="field-group">
                    <label htmlFor="search-destination">To City</label>
                    <input
                        id="search-destination"
                        list="bus-cities-list"
                        className="field-input"
                        placeholder="e.g. Hyderabad"
                        value={destination}
                        onChange={handleDestinationChange}
                    />
                </div>

                <div className="field-group">
                    <label htmlFor="search-date">Travel Date</label>
                    <input
                        id="search-date"
                        type="date"
                        className="field-input"
                        value={travelDate}
                        onChange={handleDateChange}
                    />
                </div>

                <button type="submit" className="btn btn-primary" style={{ height: "42px" }}>
                    <Search size={16} />
                    Search Buses
                </button>

                <datalist id="bus-cities-list">
                    {cityList.map(renderCityOption)}
                </datalist>
            </form>
            {errorMsg ? (
                <p className="field-error" style={{ marginTop: "8px", color: "#fecaca" }}>
                    {errorMsg}
                </p>
            ) : null}
        </div>
    );
}
