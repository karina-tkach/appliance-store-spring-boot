import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import GenericTablePage from "./GenericTablePage.jsx";
import api from "../api/api.js";
import SearchBar from "../components/SearchBar.jsx";
import {useTranslation} from "react-i18next";

export default function ManufacturersTable() {
    const [manufacturers, setManufacturers] = useState([]);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(9);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const [searchQuery, setSearchQuery] = useState("");
    const {t} = useTranslation();

    const handleSearch = () => {
        setPage(1);
        fetchManufacturers();
    };


    const fetchManufacturers = async () => {
        let url = `/manufacturers?page=${page}&pageSize=${pageSize}`;
        if (searchQuery.trim()) {
            url += `&search=${encodeURIComponent(searchQuery)}`
        }

        try {
            const response = await api.get(url);
            const data = response.data;
            setManufacturers(data?.data || []);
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
        fetchManufacturers();
    }, [page, pageSize, navigate]);

    const handleDelete = async (id) => {
        if (!window.confirm(t("manufacturer.delete"))) return;

        try {
            const response = await api.delete(`/manufacturers/${id}`);
            const data = response.data;
            setManufacturers(manufacturers.filter((e) => e.id !== id));
            alert(data.message || t("manufacturer.deleted"));

        } catch (err) {
            const message = err.response?.data?.message || t("manufacturer.deletionFailed");
            alert(message);
        }
    };

    return (
        <GenericTablePage
            title={t("manufacturer.list")}
            data={manufacturers}
            columns={[
                {name: t("manufacturer.name"), value: (e) => e.name},
            ]}
            getActions={(e) => [
                <button
                    key="update"
                    onClick={() => navigate(`/admin/manufacturers/edit/${e.id}`)}
                    className="bg-indigo-600 cursor-pointer hover:bg-indigo-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                >
                    {t("update")}
                </button>,
                <button
                    key="delete"
                    onClick={() => handleDelete(e.id)}
                    className="bg-red-600 cursor-pointer hover:bg-red-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                >
                    {t("delete")}
                </button>,
            ]}
            page={page}
            setPage={setPage}
            totalPages={totalPages}
            shouldScroll={shouldScroll}
            setShouldScroll={setShouldScroll}
            addButtonPath="/admin/manufacturers/add"
            addButtonText={t("manufacturer.add")}
            emptyMessage={t("manufacturer.notFound")}
            component={<SearchBar
                searchQuery={searchQuery}
                setSearchQuery={setSearchQuery}
                onSearch={handleSearch}
                placeholder={t("searchByName")}
            />}
        />);
}