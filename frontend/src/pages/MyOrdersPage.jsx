import React, { useEffect, useState } from "react";
import api from "../api/api.js";
import {Link, useNavigate} from "react-router-dom";
import {Frown, X} from "lucide-react";
import Pagination from "../components/Pagination.jsx";
import LoadingPage from "./LoadingPage.jsx";
import OrderDetailsModal from "../components/OrderDetailsModal.jsx";
import {useTranslation} from "react-i18next";

export default function MyOrdersPage() {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedOrder, setSelectedOrder] = useState(null);
    const [modalOpen, setModalOpen] = useState(false);
    const [page, setPage] = useState(1);
    const [pageSize] = useState(8);
    const [totalPages, setTotalPages] = useState(1);
    const [shouldScroll, setShouldScroll] = useState(false);
    const navigate = useNavigate();
    const {t} = useTranslation();

    useEffect(() => {
        const fetchOrders = async () => {
            try {
                const response = await api.get(`/orders/my?page=${page}&pageSize=${pageSize}`);
                setOrders(response.data?.data || []);
                setTotalPages(response.data?.totalPages || 1);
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
        fetchOrders();
    }, [page, pageSize, navigate]);

    const deleteOrder = async (orderId) => {
        if (!window.confirm("Are you sure you want to delete this order?")) return;
        try {
            const response = await api.delete(`/orders/${orderId}`);
            setOrders((prev) => prev.filter((o) => o.id !== orderId));
            alert(response.data.message || "Order deleted successfully");
        } catch (err) {
            const message = err.response?.data?.message || "Failed to delete order";
            alert(message);
        }
    };

    const openModal = (order) => {
        setSelectedOrder(order);
        setModalOpen(true);
    };

    const closeModal = () => {
        setSelectedOrder(null);
        setModalOpen(false);
    };

    if (loading) {
        return (
            <LoadingPage/>
        );
    }

    return (
        <div className="max-w-6xl mx-auto my-10 p-4">
            <h1 className="text-4xl font-bold text-[#1e2c75] mb-6 scroll-target">{t("myOrders")}</h1>

            {orders.length === 0 ? (
                <div
                    className="max-w-xl mx-auto bg-red-100 shadow-md rounded-2xl p-20 my-20 text-center border border-gray-200">
                    <Frown className="w-20 h-20 text-red-400 mb-6 mx-auto"/>
                    <h2 className="text-3xl font-bold text-gray-700 mb-2">
                        {t("order.no")}
                    </h2>
                    <p className="text-gray-500 text-lg flex flex-col items-center gap-5">
                        {t("userCart.text")}
                        <Link className="bg-[#1e2c75] text-white py-3 px-6 rounded-lg hover:bg-blue-800 transition"  to="/appliances">Shop Now</Link>
                    </p>
                </div>
            ) : (
                <div className="overflow-x-auto">
                    <table className="min-w-full bg-white border border-gray-200 rounded-lg">
                        <thead className="bg-gray-100">
                        <tr>
                            <th className="px-4 py-2 text-left">{t("order.date")}</th>
                            <th className="px-4 py-2 text-left">{t("order.paymentMethod")}</th>
                            <th className="px-4 py-2 text-left">{t("order.status")}</th>
                            <th className="px-4 py-2 text-right">{t("order.totalAmount")}</th>
                            <th className="px-4 py-2 text-center">{t("actions")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        {orders.map((order) => (
                            <tr
                                key={order.id}
                                className={`cursor-pointer hover:bg-gray-50 ${
                                    order.orderStatus === "CANCELLED" ? "bg-red-400 hover:bg-red-500" : ""
                                }`}
                                onClick={() => openModal(order)}
                            >
                                <td className="px-4 py-2">{order.orderDate}</td>
                                <td className="px-4 py-2">{order.paymentMethod}</td>
                                <td className="px-4 py-2">{order.orderStatus}</td>
                                <td className="px-4 py-2 text-right">₴{order.totalAmount}</td>
                                <td className="px-4 py-2 text-center">
                                    {order.orderStatus === "PENDING" && (
                                        <button
                                            onClick={(e) => {
                                                e.preventDefault()
                                                e.stopPropagation();
                                                deleteOrder(order.id);
                                            }}
                                            className="bg-red-600 p-1 rounded-lg text-white cursor-pointer hover:bg-red-700"
                                        >
                                            <X className="w-5 h-5"/>
                                        </button>
                                    )}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                    <Pagination
                        currentPage={page}
                        totalPages={totalPages}
                        setCurrentPage={setPage}
                        shouldScroll={shouldScroll}
                        setShouldScroll={setShouldScroll}
                    />
                </div>
            )}

            {modalOpen && selectedOrder && (
                <OrderDetailsModal
                    selectedOrder={selectedOrder}
                    onClose={closeModal}
                />
            )}
        </div>
    );
}
