import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import GenericTablePage from "./GenericTablePage.jsx";
import api from "../api/api.js";
import SortSelect from "../components/SortSelect.jsx";
import {useTranslation} from "react-i18next";

export default function UsersTable() {
    const [users, setUsers] = useState([]);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(5);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const [filter, setFilter] = useState("all");
    const {t} = useTranslation();


    const fetchUsers = async () => {
        let url = `/users?page=${page}&pageSize=${pageSize}`;

        if (filter !== "all") {
            url += `&role=${encodeURIComponent(filter)}`
        }

        try {
            const response = await api.get(url);
            const data = response.data;
            setUsers(data?.data || []);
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
        fetchUsers();
    }, [page, pageSize, navigate, filter]);

    const handleDelete = async (id) => {
        if (!window.confirm(t("user.delete"))) return;

        try {
            const response = await api.delete(`/users/${id}`);
            const data = response.data;
            setUsers(users.filter((e) => e.id !== id));
            alert(data.message || t("user.deleted"));

        } catch (err) {
            const message = err.response?.data?.message || t("user.deletionFailed");
            alert(message);
        }
    };

    const FILTER_OPTIONS = [
        { label: t("user.roles.all"), value: "all" },
        { label: t("user.roles.client"), value: "ROLE_CLIENT" },
        { label: t("user.roles.employee"), value: "ROLE_EMPLOYEE" }
    ];

    return (
        <GenericTablePage
            title={t("user.list")}
            data={users}
            columns={[
                {name: t("auth.name"), value: (e) => e.name},
                {name: t("auth.email"), value: (e) => e.email},
                {name: t("user.role"), value: (e) => e.role},
            ]}
            getActions={(e) => [
                <button
                    key="update"
                    onClick={() => navigate(`/users/edit/${e.id}`)}
                    className="bg-indigo-600 cursor-pointer hover:bg-indigo-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                >
                    {t("update")}
                </button>,
                e.role !== "ROLE_ADMIN" && (
                    <button
                        key="delete"
                        onClick={() => handleDelete(e.id)}
                        className="bg-red-600 cursor-pointer hover:bg-red-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                    >
                        {t("delete")}
                    </button>
                )
            ]}
            page={page}
            setPage={setPage}
            totalPages={totalPages}
            shouldScroll={shouldScroll}
            setShouldScroll={setShouldScroll}
            addButtonPath="/users/add"
            addButtonText={t("user.addEmployee")}
            emptyMessage={t("user.notFound")}
            component={
                <SortSelect
                    label={t("user.filter")}
                    value={filter}
                    onChange={(e) => {
                        setPage(1);
                        setFilter(e.target.value);
                    }}
                    options={FILTER_OPTIONS}
                />
            }
        />);
}