import {useNavigate} from "react-router-dom";
import React, {useEffect} from "react";
import {useTranslation} from "react-i18next";

export function GenericForm({
                                fields,
                                isEdit,
                                entityName = "Item",
                                onSubmit,
                                cancelPath,
                                serverError,
                                register,
                                handleSubmit,
                                errors,
                                multipart = false,
                            }) {
    const navigate = useNavigate();
    const {t} = useTranslation();

    useEffect(() => {
        const targetSection = document.querySelector(".scroll-target");
        if (targetSection) {
            targetSection.scrollIntoView({ behavior: "smooth" });
        }
    }, [serverError]);

    return (
        <div className="max-w-xl mx-auto mt-10 bg-white border-blue-900 border-2 mb-5 shadow-md rounded-xl p-6 scroll-target">
            <h2 className="text-2xl font-semibold mb-6 text-center">
                {isEdit ? `${t("update")} ${entityName}` : `${t("add")} ${entityName}`}
            </h2>

            {serverError && (
                <div className="mb-4 text-red-700 bg-red-100 border border-red-300 rounded p-3 text-sm">
                    {serverError}
                </div>
            )}

            <form onSubmit={handleSubmit(onSubmit)} {...(multipart ? { encType: "multipart/form-data" } : {})} className="space-y-4">
                {fields.map(field => {
                    if ((field.onlyWhenEdit && !isEdit) || field.disabled) return null;

                    return (
                        <>
                            {isEdit && field.name === "image" && (<div className="mt-6 text-sm text-gray-600">
                                {t("emptyImage")}
                            </div>)}
                            {isEdit && field.name === "password" && (<div className="mt-6 text-sm text-gray-600">
                                {t("emptyPassword")}
                            </div>)}
                            <div key={field.name}>
                                <label className="block text-sm font-medium mb-1">{field.label}</label>

                                {field.type === 'select' ? (
                                    <select
                                        className="w-full border border-blue-900 rounded-lg px-3 py-2"
                                        {...register(field.name, { required: field.required })}
                                    >
                                        <option value="" disabled={true}>Select {field.label.toLowerCase()}</option>
                                        {field.options.map(opt => (
                                            <option key={opt.value} value={opt.value}>{opt.label}</option>
                                        ))}
                                    </select>
                                ) :
                                    field.type === "textarea" ? (
                                            <textarea
                                                rows={3}
                                                className="w-full border border-blue-900 rounded-lg px-3 py-2 resize-none"
                                                {...register(field.name, { required: field.required,
                                                ...(field.pattern && { pattern: field.pattern }),
                                                    ...(field.min && { min: field.min }),
                                                    ...(field.max && { max: field.max }),})}
                                            />
                                        ) : (<input
                                        type={field.type}
                                        className="w-full border border-blue-900 rounded-lg px-3 py-2"
                                        {...(field.inputMode ? { inputMode: field.inputMode } : {})}
                                        {...(field.inputMode && field.inputMode === "numeric" ? {onKeyDown: (e) => {
                                            if (e.key === '.' || e.key === ',' || e.key === 'e') {
                                                e.preventDefault();
                                        }}} : {})}
                                        {...(field.step ? { step: field.step } : {})}
                                        {...register(field.name, { required: field.required, ...(field.pattern && { pattern: field.pattern }),
                                            ...(field.min && { min: field.min }),
                                            ...(field.max && { max: field.max }),})}
                                        {...(field.type === 'file' && field.accept ? { accept: field.accept } : {})}
                                    />
                                )}

                                {errors[field.name] && (
                                    <p className="text-red-500 text-sm mt-1">{errors[field.name].message || `${field.label} ${t("isRequired")}`}</p>
                                )}
                            </div>
                        </>
                    );
                })}

                <div className="flex justify-between items-center mt-6">
                    <button type="submit" className="cursor-pointer bg-blue-600 text-white px-5 py-2 rounded-lg hover:bg-blue-700 transition">
                        {isEdit ? t("update") : t("add")}
                    </button>
                    <button type="button" onClick={() => navigate(cancelPath)} className="cursor-pointer bg-gray-300 text-gray-800 px-5 py-2 rounded-lg hover:bg-gray-400 transition">
                        {t("cancel")}
                    </button>
                </div>
            </form>
        </div>
    );
}