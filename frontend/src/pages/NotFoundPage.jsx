import { Link } from 'react-router-dom';
import { AlertTriangle } from 'lucide-react';
import {useTranslation} from "react-i18next";

export default function NotFound() {
    const {t} = useTranslation();
    return (
        <div className="min-h-[82vh] flex items-center justify-center bg-gradient-to-br from-gray-100 to-blue-200 px-4">
            <div className="w-full max-w-lg bg-white shadow-xl rounded-2xl p-8 text-center">
                <div className="flex justify-center mb-6 text-red-500">
                    <AlertTriangle className="h-12 w-12" />
                </div>
                <h1 className="text-6xl font-extrabold text-gray-800 mb-2">404</h1>
                <h2 className="text-2xl font-semibold text-gray-600 mb-4">{t("notFound.title")}</h2>
                <p className="text-gray-500 mb-6 text-lg">
                    {t("notFound.text")}
                </p>
                <Link
                    to="/"
                    className="inline-block bg-[#1e2c75] text-white font-medium px-5 py-2.5 rounded-lg shadow hover:bg-blue-700 transition"
                >
                    ⬅ {t("notFound.goHome")}
                </Link>
            </div>
        </div>
    );
}
