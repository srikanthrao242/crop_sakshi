export const dateOrUndefined = (dateTime: string | Date | undefined): Date | undefined => {
    try {
        if (typeof dateTime === "string")
            return new Date(dateTime);
        else return undefined;
    } catch (e) {
        return undefined;
    }
}

export const formatDateToLocalDate = (date: Date): string => {
    // Ensure the date is a JavaScript Date object
    if (!(date instanceof Date)) {
        throw new Error('Input must be a Date object');
    }

    // Format the date to yyyy-MM-dd
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0'); // Months are zero-based
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

export const asJSX = (icon: React.ReactNode): JSX.Element => icon as JSX.Element;

