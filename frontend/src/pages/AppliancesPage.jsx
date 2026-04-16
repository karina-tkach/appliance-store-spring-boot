import React, {useEffect, useMemo, useState} from "react";
import {useNavigate, useSearchParams} from "react-router-dom";
import api from "../api/api.js";
import SearchBar from "../components/SearchBar.jsx";
import {Frown} from "lucide-react";
import Pagination from "../components/Pagination.jsx";
import ApplianceCard from "../components/ApplianceCard.jsx";
import SortSelect from "../components/SortSelect.jsx";
import Filter from "../components/Filter.jsx";
import {useTranslation} from "react-i18next";

export default function AppliancesPage() {
    const [appliances, setAppliances] = useState([]);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(12);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const [loading, setLoading] = useState(true);
    const [searchParams] = useSearchParams();
    const { t } = useTranslation();

    const DEFAULT_SORT = "name,asc";

    const EMPTY_FILTERS = {
        categories: [],
        powerTypes: [],
        manufacturerNames: []
    };

    const [searchQuery, setSearchQuery] = useState("");
    const [sort, setSort] = useState(DEFAULT_SORT);
    const [filtersOpen, setFiltersOpen] = useState(false);
    const [filters, setFilters] = useState(() => ({
        categories: [],
        powerTypes: [],
        manufacturerNames: searchParams.get("manufacturer")
            ? [searchParams.get("manufacturer")]
            : []
    }));
    const [manufacturers, setManufacturers] = useState([]);

    const fetchManufacturers = async () => {
        let url = "/manufacturers/all";
        try {
            const response = await api.get(url);
            const data = response.data;
            setManufacturers(data || []);

        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            navigate('/error', {
                state: {
                    message: message,
                    code: status
                }
            });
        }
    };

    useEffect(() => {
        fetchManufacturers();
    }, []);


    const FILTERS_CONFIG = useMemo(() => [
        {
            key: "categories",
            label: t("filters.categories"),
            options: ["BIG", "MEDIUM", "SMALL"].map(value => ({
                label: t(`filters.categoryOptions.${value}`),
                value
            }))
        },
        {
            key: "powerTypes",
            label: t("filters.powerTypes"),
            options: ["AC220", "AC110", "ACCUMULATOR"].map(value => ({
                label: t(`filters.powerOptions.${value}`),
                value
            }))
        },
        {
            key: "manufacturerNames",
            label: t("filters.manufacturerNames"),
            options: manufacturers.map(m => ({
                label: m.name, // optional: translate if needed
                value: m.name
            }))
        }
    ], [manufacturers]);

    const handleApplyFilters = (newFilters) => {
        setPage(1);
        setFilters(newFilters);
        setFiltersOpen(false);
    };

    const buildFilterParams = (filters) => {
        const params = new URLSearchParams();

        if (filters.categories.length) {
            params.set("categories", filters.categories.join(","));
        }

        if (filters.powerTypes.length) {
            params.set("powerTypes", filters.powerTypes.join(","));
        }

        if (filters.manufacturerNames.length) {
            params.set("manufacturerNames", filters.manufacturerNames.join(","));
        }

        return params.toString();
    };

    const fetchAppliances = async () => {
        let url = `/appliances?page=${page}&pageSize=${pageSize}&sort=${sort}`;
        if (searchQuery.trim()) {
            url += `&search=${encodeURIComponent(searchQuery)}`
        }
        const filterParams = buildFilterParams(filters);
        if (filterParams) {
            url += `&${filterParams}`;
        }

        try {
            const response = await api.get(url);
            const data = response.data;
            setAppliances(data?.data || []);
            setTotalPages(data?.totalPages || 1);

        } catch (err) {
            const status = err.response?.status || 500;
            const message = err.response?.data?.message || t("errorText");
            navigate('/error', {
                state: {
                    message: message,
                    code: status
                }
            });
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchAppliances();
    }, [page, pageSize, navigate, sort, filters]);

    const handleSearch = () => {
        setPage(1);
        setFilters(EMPTY_FILTERS);
        setSort(DEFAULT_SORT);
        fetchAppliances();
    };

    const SORT_OPTIONS = [
        { label: t("nameSortAsc"), value: "name,asc" },
        { label: t("nameSortDesc"), value: "name,desc" },
        { label: t("priceSortAsc"), value: "price,asc" },
        { label: t("priceSortDesc"), value: "price,desc" }
    ];

    return (
        <div className="min-h-[82vh] bg-gradient-to-br from-blue-50 to-blue-100">
            <div className="max-w-7xl mx-20 p-6 scroll-target">
                <div className="text-center mb-10">
                    <p className="text-[#1e2c75] text-5xl font-extrabold my-2">{t("ourAppliances")}</p>
                    <h2 className="text-2xl italic font-bold text-[#1e2c75B3] mb-5 scroll-target">{t("ourAppliancesText")}</h2>
                    <div className="flex flex-col items-end gap-4">
                        <SearchBar
                            searchQuery={searchQuery}
                            setSearchQuery={setSearchQuery}
                            onSearch={handleSearch}
                            placeholder={t("searchAppliancePlaceholder")}
                        />
                        <div className="flex items-center gap-7">
                        <SortSelect
                            label={t("sortBy")}
                            value={sort}
                            onChange={(e) => {
                                setPage(1);
                                setSort(e.target.value);
                            }}
                            options={SORT_OPTIONS}
                        />

                        <Filter
                            isOpen={filtersOpen}
                            setIsOpen={setFiltersOpen}
                            onApply={handleApplyFilters}
                            filtersConfig={FILTERS_CONFIG}
                            appliedFilters={filters}/>
                        </div>
                    </div>
                </div>

                {loading && (
                    <div className="mx-20">
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mt-6">
                            {Array.from({ length: pageSize }).map((_, i) => (
                                <div className="animate-pulse bg-white rounded-xl h-[452px] shadow" key={i} />
                            ))}
                        </div>
                    </div>
                )}

                {!loading && appliances.length === 0 ? (
                    <div
                        className="max-w-xl mx-auto bg-red-100 shadow-md rounded-2xl p-20 my-20 text-center border border-gray-200">
                        <Frown className="w-20 h-20 text-red-400 mb-6 mx-auto"/>
                        <h2 className="text-3xl font-bold text-gray-700 mb-2">
                            {t("noAppliances")}
                        </h2>
                        <p className="text-gray-500 text-lg">
                            {t("adjustFiltersSearch")}
                        </p>
                    </div>
                ) : (
                    !loading && (
                        <div className="mx-20">
                            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mt-6">
                                {appliances.map((appliance) => (
                                    <ApplianceCard key={appliance.id} appliance={appliance}/>
                                ))}
                            </div>

                            <Pagination
                                currentPage={page}
                                totalPages={totalPages}
                                setCurrentPage={setPage}
                                shouldScroll={shouldScroll}
                                setShouldScroll={setShouldScroll}
                            />
                        </div>
                    )
                )}
            </div>
        </div>
    );
}