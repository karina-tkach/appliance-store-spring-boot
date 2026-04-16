import React from "react";
import { useTranslation } from "react-i18next";

export default function Footer() {
    const {t} = useTranslation();
    return (
        <footer className="bg-[#1e2c75] text-white py-6">
            <div className="container mx-auto text-center">
                &copy; {new Date().getFullYear()} {t("footer")}
            </div>
        </footer>
    );
}