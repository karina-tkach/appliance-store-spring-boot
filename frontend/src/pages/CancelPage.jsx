import { Link } from 'react-router-dom';
import { Frown } from 'lucide-react';
import {useTranslation} from "react-i18next";

function CancelPage() {
    const {t} = useTranslation();

    return (
        <div className="max-h-[92vh] h-[82vh] flex flex-col items-center justify-center bg-yellow-100 px-4">
            <div className="bg-white rounded-2xl shadow-xl p-8 max-w-md w-full text-center border-2 border-yellow-400">
                <Frown className="w-16 h-16 text-yellow-500 mx-auto mb-4" />
                <h1 className="text-3xl font-bold text-yellow-700 mb-2">{t("payment.cancelTitle")}</h1>
                <p className="text-gray-700 mb-6">
                    {t("payment.cancelText")}
                </p>
                <Link
                    to="/"
                    className="inline-block bg-yellow-500 hover:bg-yellow-600 text-white font-semibold py-2 px-4 rounded-xl transition"
                >
                    {t("returnHome")}
                </Link>
            </div>
        </div>
    );
}

export default CancelPage;