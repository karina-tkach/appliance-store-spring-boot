import React, { useEffect } from "react";
import {useTranslation} from "react-i18next";

const Pagination = ({
                        currentPage,
                        totalPages,
                        setCurrentPage,
                        shouldScroll,
                        setShouldScroll,
                    }) => {
    useEffect(() => {
        if (shouldScroll) {
            const targetSection = document.querySelector(".scroll-target");
            if (targetSection) {
                targetSection.scrollIntoView({ behavior: "smooth" });
            }
            setShouldScroll(false);
        }
    }, [currentPage, shouldScroll, setShouldScroll]);

    const { t } = useTranslation();

    const renderPageNumbers = () => {
        let pages = [];

        if (totalPages <= 6) {
            // show all pages if total pages <= 6
            pages = Array.from({ length: totalPages }, (_, i) => i + 1);
        } else {
            // show first 3, ellipsis, last 3 pages
            pages = [1, 2, 3, "...", totalPages - 2, totalPages - 1, totalPages];
        }

        return pages.map((page, index) => (
            <button
                key={index}
                onClick={() => {
                    if (page !== "...") {
                        setCurrentPage(page);
                        setShouldScroll(true);
                    }
                }}
                className={`px-3 py-1 rounded-lg disabled:opacity-50 cursor-pointer disabled:cursor-default ${
                    currentPage === page ? "bg-gray-200 border-2 border-blue-900 font-bold" : "hover:bg-gray-100"
                }`}
                disabled={page === "..."}
            >
                {page}
            </button>
        ));
    };

    return (
        <div className="mt-8">
            <div className="flex justify-center items-center space-x-2">
                <button
                    onClick={() => {
                        setCurrentPage(Math.max(currentPage - 1, 1));
                        setShouldScroll(true);
                    }}
                    disabled={currentPage === 1}
                    className="px-3 py-1 cursor-pointer disabled:cursor-default text-black hover:bg-gray-100 rounded-lg flex items-center disabled:opacity-50"
                    aria-label="Previous page"
                >
                    {t("previous")}
                </button>

                {renderPageNumbers()}

                <button
                    onClick={() => {
                        setCurrentPage(Math.min(currentPage + 1, (totalPages > 0 ? totalPages : 1)));
                        setShouldScroll(true);
                    }}
                    disabled={totalPages === 0 || currentPage === totalPages}
                    className="px-3 py-1 cursor-pointer disabled:cursor-default text-black hover:bg-gray-100 rounded-lg flex items-center disabled:opacity-50"
                >
                    {t("next")}
                </button>
            </div>
        </div>
    );
};

export default Pagination;