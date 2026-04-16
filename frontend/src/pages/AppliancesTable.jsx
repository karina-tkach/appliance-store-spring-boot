import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import GenericTablePage from "./GenericTablePage.jsx";
import api from "../api/api.js";
import SearchBar from "../components/SearchBar.jsx";
import {useTranslation} from "react-i18next";

export default function AppliancesTable() {
    const [appliances, setAppliances] = useState([]);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(5);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const [searchQuery, setSearchQuery] = useState("");
    const {t} = useTranslation();

    const handleSearch = () => {
        setPage(1);
        fetchAppliances();
    };


    const fetchAppliances = async () => {
        let url = `/appliances?page=${page}&pageSize=${pageSize}`;
        if (searchQuery.trim()) {
            url += `&search=${encodeURIComponent(searchQuery)}`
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
        }
    };

    useEffect(() => {
        fetchAppliances();
    }, [page, pageSize, navigate]);

    const handleDelete = async (id) => {
        if (!window.confirm(t("appliance.delete"))) return;

        try {
            const response = await api.delete(`/appliances/${id}`);
            const data = response.data;
            setAppliances(appliances.filter((e) => e.id !== id));
            alert(data.message || t("appliance.deleted"));

        } catch (err) {
            const message = err.response?.data?.message || t("appliance.deletionFailed");
            alert(message);
        }
    };

    return (
        <GenericTablePage
            title={t("appliance.list")}
            data={appliances}
            columns={[
                {name: t("appliance.name"), value: (e) => e.name, isWrappable: true},
                {name: t("appliance.category"), value: (e) => e.category},
                {name: t("appliance.modelCode"), value: (e) => e.modelCode, breakMode: "break-all"},
                {name: t("appliance.manufacturer"), value: (e) => e.manufacturer?.name},
                { name: `${t("appliance.powerType")} / ${t("appliance.power")}`, value: (e) => `${e.powerType}/${e.power}`, isWrappable: true, breakMode: "break-all" },
                { name: t("appliance.characteristic"), value: (e) => e.characteristic, isWrappable: true },
                { name: t("appliance.description"), value: (e) => e.description, isWrappable: true, breakMode: "break-words" },
                { name: t("appliance.price"), value: (e) => e.price },
                { name: t("appliance.availableQuantity"), value: (e) => e.quantityAvailable },
                { name: t("appliance.image"), value: (e) => (
                        <img
                            src={`${e.imageUrl}`}
                            alt={e.name}
                            className="min-w-[120px] h-[120px] object-cover rounded-md border"
                            onError={(err) => (err.currentTarget.style.display = "none")}
                        />
                    ),},
            ]}
            getActions={(e) => [
                <div className="flex flex-col gap-2">
                    <button
                    key="update"
                    onClick={() => navigate(`/admin/appliances/edit/${e.id}`)}
                    className="bg-indigo-600 cursor-pointer hover:bg-indigo-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                >
                        {t("update")}
                </button>
                <button
                    key="delete"
                    onClick={() => handleDelete(e.id)}
                    className="bg-red-600 cursor-pointer hover:bg-red-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                >
                    {t("delete")}
                </button>
                </div>,
            ]}
            page={page}
            setPage={setPage}
            totalPages={totalPages}
            shouldScroll={shouldScroll}
            setShouldScroll={setShouldScroll}
            addButtonPath="/admin/appliances/add"
            addButtonText={t("addAppliance")}
            emptyMessage={t("noAppliancesFound")}
            component={<SearchBar
                searchQuery={searchQuery}
                setSearchQuery={setSearchQuery}
                onSearch={handleSearch}
                placeholder={t("searchAppliancePlaceholder")}
            />}
        />);
}