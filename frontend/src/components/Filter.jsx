import {FunnelPlus} from "lucide-react";
import FilterDrawer from "./FilterDrawer.jsx";
import React from "react";
import {useTranslation} from "react-i18next";

export default function Filter({isOpen,
                               setIsOpen,
                               onApply,
                               filtersConfig,
                               appliedFilters}) {
    const { t } = useTranslation();

    return (
    <div>
        <button
            onClick={() => setIsOpen(true)}
            className="flex items-center justify-between px-4 py-2 rounded-md border cursor-pointer bg-[#1e2c75] hover:bg-[#1e2c75]/70 text-white"
        >
            <FunnelPlus className="w-5 h-5 mr-2"/>
            {t("filter")}
        </button>

        <FilterDrawer
            isOpen={isOpen}
            onClose={() => setIsOpen(false)}
            onApply={onApply}
            filtersConfig={filtersConfig}
            appliedFilters={appliedFilters}
        />
    </div>);
}