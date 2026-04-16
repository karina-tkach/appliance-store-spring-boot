import {X} from "lucide-react";
import {Link} from "react-router-dom";
import React from "react";
import {useTranslation} from "react-i18next";

export default function OrderDetailsModal({selectedOrder, onClose}) {
    const {t} = useTranslation();

    if (!selectedOrder) return null;
    return (<div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70">
        <div className="bg-white rounded-xl max-w-3xl w-full p-6 relative max-h-[90vh] overflow-y-auto">
            <button
                onClick={onClose}
                className="absolute cursor-pointer top-4 right-4 text-gray-500 hover:text-gray-700 font-bold text-xl"
            >
                <X/>
            </button>
            <h2 className="text-4xl text-[#1e2c75] font-extrabold mb-4">{t("order.details")}</h2>

            <h3 className="text-lg font-semibold mb-2">{t("order.shipmentDetails")}</h3>
            <div className="mb-4 border p-4 rounded bg-gray-50 space-y-1">
                <p>
                    <strong>{t("order.name")}:</strong> {selectedOrder.shipmentDetails.firstName}{" "}
                    {selectedOrder.shipmentDetails.lastName}
                </p>
                <p>
                    <strong>{t("order.phone")}:</strong> {selectedOrder.shipmentDetails.phoneNumber}
                </p>
                <p>
                    <strong>{t("order.email")}:</strong> {selectedOrder.email}
                </p>
                <p>
                    <strong>{t("order.address")}:</strong> {selectedOrder.shipmentDetails.city},{" "}
                    {selectedOrder.shipmentDetails.address},{" "}
                    {selectedOrder.shipmentDetails.postalCode}
                </p>
            </div>

            <h3 className="text-lg font-semibold mb-2">{t("order.items")}</h3>
            <div className="rounded-xl overflow-hidden border border-gray-400">
                <table className="w-full">
                    <thead className="bg-gray-100">
                    <tr>
                        <th colSpan={2} className="px-3 py-2 text-left">{t("order.appliance")}</th>
                        <th className="px-3 py-2 text-left">{t("order.quantity")}</th>
                        <th className="px-3 py-2 text-right">{t("order.price")}</th>
                        <th className="px-3 py-2 text-right">{t("order.total")}</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-blue-950">
                    {selectedOrder.orderItems.map((item) => (
                        <tr key={item.id} className="hover:bg-gray-100">
                            <td className="px-3 py-2">
                                {item.applianceImage && (
                                    <img
                                        src={`${item.applianceImage}`}
                                        alt={item.applianceName}
                                        className="max-h-25 object-cover rounded-xl shadow-md border border-blue-900"
                                    />
                                )}
                            </td>
                            <td className="px-3 py-2">
                                <Link
                                    to={`/appliances/${item.applianceId}`}
                                    className="text-blue-600 hover:underline"
                                    onClick={(e) => e.stopPropagation()}
                                >
                                    {item.applianceName}
                                </Link>
                            </td>
                            <td className="px-3 py-2">{item.quantity}</td>
                            <td className="px-3 py-2 text-right">₴{item.price}</td>
                            <td className="px-3 py-2 text-right">₴{item.totalAmount}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </div>
    </div>);
}