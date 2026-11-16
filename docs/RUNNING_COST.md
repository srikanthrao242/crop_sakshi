# Running cost estimate (17 November 2026)

An estimate for the submission, not a quote. Prices are AWS Mumbai (ap-south-1) on-demand list prices taken from public
price aggregators in November 2026; confirm them in the AWS Pricing Calculator before budgeting. ₹94 = $1. Before GST.

## Workload, measured on the demo system

| Measure | Value | How |
|---|---|---|
| Satellite reading time | ~3.2 s per scene per site (8 workers) | Shapur job 16 Nov: 96 scene reads, 2 sites, 305 s |
| New scenes per site per week | ~2.6 (optical + radar) | Shapur: 138 optical + 34 radar scenes found over ~33 weeks, 2 sites |
| Reading per village per week | ~17 s (2 sites per village) | 3.2 s × 2.6 × 2 |
| Readings per field per year | 134 (clear, cloudy and radar) | `parcel_feature`, Shapur, last 365 days |
| Storage per reading | ~285 bytes incl. indexes | `parcel_feature`: 410,777 rows, 117 MB |
| Storage per field per year | ~38 KB | 134 × 285 B |

## Sizes

* Pilot: one mandal ≈ 25 villages (10,650 villages / 439 mandals) and ≈ 52,000 survey numbers (2.29 crore / 439).
* State: 2.29 crore survey numbers (Hans India, 2026), 10,650 villages (LGD). Weekly reading 10,650 × 17 s ≈ 49 h,
  ×3 for more fields per village than Shapur ≈ 150 h a week ≈ 640 instance-hours a month.
* Storage: 2.29 crore × 38 KB ≈ 0.9 TB a year; 1.5 TB provisioned (raw readings kept two years, then season features).
* SMS: one farmer per three survey numbers, four OTP sign-ins a year, ₹0.15 each.

## Prices used (USD, on-demand, Mumbai)

| Item | Price |
|---|---|
| EC2 m7g.large (2 vCPU, 8 GB) | $0.0583/h (m7g.xlarge, 2xlarge scale linearly) |
| RDS PostgreSQL db.m7g.large | $0.240/h (db.m7g.2xlarge = 4×; Multi-AZ = 2×) |
| RDS gp3 storage | $0.131 per GB-month |
| Application Load Balancer | $0.0239/h + $0.008 per LCU-hour (5 LCU assumed) |
| OTP SMS (DLT transactional) | ₹0.10–0.25; ₹0.15 used |

## Result (per month)

| Item | Pilot | State |
|---|---|---|
| Satellite imagery | ₹0 | ₹0 |
| App servers (pilot 1 × m7g.large; state 2 × m7g.xlarge + ALB) | ₹4,000 | ₹20,400 |
| Satellite reading and models (pilot m7g.large always on; state m7g.2xlarge 640 h) | ₹4,000 | ₹14,000 |
| PostGIS (pilot db.m7g.large single-AZ + 50 GB; state db.m7g.2xlarge Multi-AZ + 1.5 TB) | ₹17,100 | ₹1.69 lakh |
| Data transfer, backups, monitoring (+15% of the above) | ₹3,800 | ₹30,500 |
| Farmer OTP SMS | ₹900 | ₹3.8 lakh |
| **Total** | **≈ ₹30,000 (₹3.6 lakh a year)** | **≈ ₹6.2 lakh (₹74 lakh a year, ~32 paise per survey number)** |

Not included: staff, officers' phones, SMS DLT registration fees, development, GST. Cheaper options: reserved
instances or savings plans, self-managed PostGIS on EC2, longer sign-in sessions or WhatsApp authentication.

## Sources

* EC2 m7g.large, Mumbai: https://cloudprice.net/aws/ec2/instances/m7g.large, https://www.devzero.io/instances/aws/m7g.large
* RDS db.m7g.large and gp3, Mumbai: https://bminfotrade.com/blog/cloud-computing/aws-rds-pricing-2026-mysql-postgresql-and-sql-server-costs
* ALB, Mumbai: https://cloudcostdb.com/aws/networking/load-balancers/, https://clowdey.ai/blog/load-balancer-costs/
* OTP SMS, India: https://www.messagecentral.com/blog/sms-otp-pricing-india, https://fast2sms.com/pricing
* Survey numbers in Telangana: https://www.thehansindia.com/telangana/telangana-govt-gearing-up-for-largest-ever-land-re-survey-1088183
* USD/INR, 16 Nov 2026: https://www.bookmyforex.com/currency-converter/usd-to-inr/chart/
