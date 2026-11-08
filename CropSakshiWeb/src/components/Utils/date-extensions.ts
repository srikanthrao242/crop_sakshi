// src/components/Utils/date-extensions.ts

declare global {
  interface Date {
    isLeapYear(): boolean;
    getDaysInMonth(): number;
    addMonths(value: number): Date;
    diff(date2: Date | string, interval: string): number | undefined;
  }

  interface DateConstructor {
    isLeapYear(year: number): boolean;
    getDaysInMonth(year: number, month: number): number;
    diff(date2: Date | string, interval: string): number | undefined;
  }
}

Date.isLeapYear = function (year: number): boolean {
  return (year % 4 === 0 && year % 100 !== 0) || year % 400 === 0;
};

Date.prototype.isLeapYear = function (): boolean {
  const year = this.getFullYear();
  return Date.isLeapYear(year);
};

Date.getDaysInMonth = function (year: number, month: number): number {
  return [31, Date.isLeapYear(year) ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31][month];
};

Date.prototype.getDaysInMonth = function (): number {
  const month = this.getMonth();
  const year = this.getFullYear();
  return Date.getDaysInMonth(year, month);
};

Date.prototype.addMonths = function (value: number): Date {
  const day = this.getDate();
  this.setDate(1);
  this.setMonth(this.getMonth() + value);
  this.setDate(Math.min(day, this.getDaysInMonth()));
  return this;
};

Date.prototype.diff = function (date2: Date | string, interval: string): number | undefined {
  const second = 1000, minute = second * 60, hour = minute * 60, day = hour * 24, week = day * 7;

  const d1 = this; // Ensure date1 is a Date object
  const d2 = new Date(date2); // Ensure date2 is a Date object

  const timediff = d2.getTime() - d1.getTime(); // Get time difference in milliseconds
  if (isNaN(timediff)) return NaN;

  switch (interval) {
    case "years":
      return d2.getFullYear() - d1.getFullYear();
    case "months":
      return (d2.getFullYear() * 12 + d2.getMonth()) - (d1.getFullYear() * 12 + d1.getMonth());
    case "weeks":
      return Math.floor(timediff / week);
    case "days":
      return Math.floor(timediff / day);
    case "hours":
      return Math.floor(timediff / hour);
    case "minutes":
      return Math.floor(timediff / minute);
    case "seconds":
      return Math.floor(timediff / second);
    default:
      return undefined; // Return undefined if the interval is invalid
  }
}

// Add this line to make the file a module
export { };
