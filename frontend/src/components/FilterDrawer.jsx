import React, { useEffect, useState } from "react";
import {Trash2, X} from "lucide-react";
import {useTranslation} from "react-i18next";

export default function FilterDrawer({
                                         isOpen,
                                         onClose,
                                         onApply,
                                         filtersConfig,
                                         appliedFilters
                                     }) {
    const [draftFilters, setDraftFilters] = useState({});
    const { t } = useTranslation();

    // Reset draft when opening
    useEffect(() => {
        if (isOpen) {
            setDraftFilters(appliedFilters);
        }
    }, [isOpen, appliedFilters]);

    const toggleValue = (groupKey, value) => {
        setDraftFilters(prev => {
            const current = prev[groupKey] || [];
            return {
                ...prev,
                [groupKey]: current.includes(value)
                    ? current.filter(v => v !== value)
                    : [...current, value]
            };
        });
    };

    const buildEmptyFilters = (filtersConfig) =>
        filtersConfig.reduce((acc, filter) => {
            acc[filter.key] = [];
            return acc;
        }, {});

    const handleClear = () => {
        const empty = buildEmptyFilters(filtersConfig);
        setDraftFilters(empty);
    };

    if (!isOpen) return null;

    return (
        <div className="fixed inset-0 z-100 flex">
            <div
                className="flex-1 bg-black/40"
                onClick={onClose}
            />

            <div className="w-[360px] bg-white h-full shadow-xl p-6 flex flex-col">
                <div className="flex justify-between items-center mb-4">
                    <h2 className="text-3xl font-extrabold text-[#1e2c75]">
                        {t("filtersText")}{' '}
                        <button className="bg-red-800 text-white p-1 rounded-md"
                        onClick={handleClear}>
                            <Trash2 className="w-6 h-6 cursor-pointer"/>
                        </button>
                    </h2>

                    <button onClick={onClose}>
                        <X className="w-6 h-6 cursor-pointer hover:bg-gray-200" />
                    </button>
                </div>

                <div className="flex-1 overflow-y-auto space-y-6">
                    {filtersConfig.map(group => (
                        <div key={group.key}>
                            <hr/>
                            <h3 className="font-semibold text-xl mb-2">
                                {group.label}
                            </h3>

                            <div className="space-y-2">
                                {group.options.map(opt => (
                                    <label
                                        key={opt.value}
                                        className="flex items-center gap-2 text-lg cursor-pointer"
                                    >
                                        <input
                                            type="checkbox"
                                            className="cursor-pointer"
                                            checked={
                                                draftFilters[group.key]?.includes(opt.value) || false
                                            }
                                            onChange={() =>
                                                toggleValue(group.key, opt.value)
                                            }
                                        />
                                        <span>{opt.label}</span>
                                    </label>
                                ))}
                            </div>
                        </div>
                    ))}
                </div>

                <div className="flex gap-3 pt-4 border-t">
                    <button
                        onClick={onClose}
                        className="flex-1 py-2 rounded-md border cursor-pointer hover:bg-gray-200"
                    >
                        {t("cancel")}
                    </button>
                    <button
                        onClick={() => onApply(draftFilters)}
                        className="flex-1 py-2 rounded-md bg-[#1e2c75] cursor-pointer hover:bg-blue-800 text-white"
                    >
                        {t("apply")}
                    </button>
                </div>
            </div>
        </div>
    );
}
