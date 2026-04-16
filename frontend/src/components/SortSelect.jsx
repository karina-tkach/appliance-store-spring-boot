import React from "react";

export default function SortSelect({
                                       label = "Sort by",
                                       value,
                                       onChange,
                                       options = []
                                   }) {
    return (
        <div className="flex text-lg flex-col md:flex-row gap-3 items-start md:items-center">
            <label className="font-semibold mr-2">
                {label}:
            </label>

            <select
                value={value}
                onChange={onChange}
                className="border rounded px-2 py-1 bg-white"
            >
                {options.map(option => (
                    <option key={option.value} value={option.value}>
                        {option.label}
                    </option>
                ))}
            </select>
        </div>
    );
}
