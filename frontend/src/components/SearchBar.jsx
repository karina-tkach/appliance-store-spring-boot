import React from "react";
import { Search } from "lucide-react";

const SearchBar = ({ searchQuery, setSearchQuery, onSearch, placeholder = "Search" }) => {
    const handleChange = (e) => {
        const value = e.target.value;
        setSearchQuery(value);
    };
    return (
        <div className="flex items-center border-[#1e2c75] border-2 rounded-lg px-2 py-2 md:w-[350px] w-full bg-white shadow-sm mt-5">
            <input
                type="text"
                placeholder={placeholder}
                value={searchQuery}
                onChange={handleChange}
                onKeyDown={(e) => {
                    if (e.key === "Enter") {
                        onSearch();
                    }
                }}
                className="outline-none w-full text-gray-600 text-xl placeholder-gray-400 bg-transparent"
            />
            <button
                onClick={onSearch}
                className="cursor-pointer ml-2 py-1 px-2 rounded-md border-2 border-[#1e2c75] text-[#1e2c75] bg-[#1e2c75]/20 hover:bg-[#1e2c75]/30 transition"
            >
                <Search className="w-6 h-6" />
            </button>
        </div>
    );
};

export default SearchBar;