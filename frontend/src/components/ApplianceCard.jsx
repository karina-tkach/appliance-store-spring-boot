import React from "react";
import { Link } from "react-router-dom";
import {ArrowUpRight} from "lucide-react";
import AddToCartButton from "./AddToCartButton.jsx";
import {useTranslation} from "react-i18next";

const ApplianceCard = ({ appliance }) => {
    const {t} = useTranslation();
    return (
        <Link to={`/appliances/${appliance.id}`} onClick={() => window.scrollTo({ top: 0, behavior: "smooth" })}
              className="bg-white rounded-2xl border border-blue-100 shadow-md hover:shadow-xl transition-all overflow-hidden flex flex-col">
            {appliance.imageUrl && (
                <img
                    src={appliance.imageUrl}
                    alt={appliance.name}
                    className="w-full h-60 object-cover hover:scale-105 transition-transform duration-300"
                />
            )}
            <div className="p-5 flex flex-col flex-grow justify-between">
                <div
                    className="text-2xl font-bold text-[#1e2c75] w-full flex items-center justify-between hover:text-blue-800"
                >
                    {appliance.name}
                    <ArrowUpRight className="ml-5 w-5 h-5" />
                </div>

                <div className="text-left text-gray-700 break-all">
                <p>{t("appliance.manufacturer")}: {appliance.manufacturer.name}</p>
                <p>{t("appliance.characteristic")}: {appliance.characteristic}</p>
                <p>{t("appliance.modelCode")}: {appliance.modelCode}</p>
                    <div className="mt-5 flex justify-between items-center">
                        <p className="text-[#1e2c75] font-extrabold text-3xl">₴ {appliance.price}</p>
                        <AddToCartButton appliance ={appliance}/>
                    </div>
                </div>
            </div>
        </Link>
    );
};

export default ApplianceCard;