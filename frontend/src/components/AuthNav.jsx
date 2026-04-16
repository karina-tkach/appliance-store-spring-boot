import { Link } from "react-router-dom";
import { LogIn, LogOut, UserPlus } from "lucide-react";
import {useTranslation} from "react-i18next";

export default function AuthNav({ isLoggedIn, onLogout }) {
    const { t } = useTranslation();
    return isLoggedIn ? (
        <button onClick={onLogout} className="flex cursor-pointer items-center gap-1 hover:text-blue-200 transition">
            <LogOut className="w-5 h-5" />
            {t("logout")}
        </button>
    ) : (
        <>
            <Link to="/login" className="flex cursor-pointer items-center gap-1 hover:text-blue-200 transition">
                <LogIn className="w-5 h-5" />
                {t("login")}
            </Link>
            <Link to="/register" className="flex cursor-pointer items-center gap-1 hover:text-blue-200 transition">
                <UserPlus className="w-5 h-5" />
                {t("register")}
            </Link>
        </>
    );
}