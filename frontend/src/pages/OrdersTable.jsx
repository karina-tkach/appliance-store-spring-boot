import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import GenericTablePage from "./GenericTablePage.jsx";
import api from "../api/api.js";
import OrderDetailsModal from "../components/OrderDetailsModal.jsx";
import {useTranslation} from "react-i18next";

export default function OrdersTable() {
    const [orders, setOrders] = useState([]);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(8);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const [selectedOrder, setSelectedOrder] = useState(null);
    const [modalOpen, setModalOpen] = useState(false);
    const {t} = useTranslation();

    const openModal = (order) => {
        setSelectedOrder(order);
        setModalOpen(true);
    };

    const closeModal = () => {
        setSelectedOrder(null);
        setModalOpen(false);
    };


    const fetchOrders = async () => {
        let url = `/orders?page=${page}&pageSize=${pageSize}`;

        try {
            const response = await api.get(url);
            const data = response.data;
            setOrders(data?.data || []);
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
        fetchOrders();
    }, [page, pageSize, navigate]);


    return (
        <>
        <GenericTablePage
            title={t("order.list")}
            data={orders}
            columns={[
                {name: t("order.date"), value: (e) => e.orderDate},
                {name: t("order.paymentMethod"), value: (e) => e.paymentMethod},
                {name: t("order.status"), value: (e) => e.orderStatus},
                {name: t("order.totalAmount"), value: (e) => e.totalAmount},
            ]}
            onRowClick={openModal}
            getActions={(e) =>
                e.orderStatus !== "DELIVERED" && e.orderStatus !== "CANCELLED"
                    ? [
                        <div key="actions" className="flex flex-col gap-2">
                            <button
                                onClick={(event) => {
                                    event.preventDefault();
                                    event.stopPropagation();
                                    navigate(`/admin/orders/edit/${e.id}`)}}
                                className="bg-indigo-600 cursor-pointer hover:bg-indigo-700 text-white px-3 py-1 rounded-md text-sm font-semibold"
                            >
                                {t("order.updateStatus")}
                            </button>
                        </div>,
                    ]
                    : []}
            page={page}
            setPage={setPage}
            totalPages={totalPages}
            shouldScroll={shouldScroll}
            setShouldScroll={setShouldScroll}
            emptyMessage={t("order.notFound")}
        />
            {modalOpen && selectedOrder && (
                <OrderDetailsModal
                    selectedOrder={selectedOrder}
                    onClose={closeModal}
                />
            )}
            </>);
}