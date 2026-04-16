import React from "react";
import { Link } from "react-router-dom";
import { ArrowUpRight } from "lucide-react";

const ManufacturerCard = ({ manufacturer }) => {
    return (
        <Link to={`/appliances?manufacturer=${encodeURIComponent(manufacturer.name)}`} onClick={() => window.scrollTo({ top: 0, behavior: "smooth" })}
              className="bg-white min-h-30 rounded-2xl border border-green-100 shadow-md hover:shadow-xl transition-all overflow-hidden flex flex-col">
            <div className="p-5 flex flex-col flex-grow items-center justify-center">
                <div
                    className="break-all min-w-0 text-4xl font-bold text-[#1e2c75] flex items-center justify-between hover:text-blue-800"
                >
                    {manufacturer.name}
                    <ArrowUpRight className="ml-5 w-5 h-5 flex-shrink-0" />
                </div>
            </div>
        </Link>
    );
};

export default ManufacturerCard;