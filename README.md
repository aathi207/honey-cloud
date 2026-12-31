🍯 Honey Cloud — Cloud Infrastructure Control Plane

Honey Cloud is an AWS-inspired cloud infrastructure management console built with React, Vite, and a Java Spring Boot REST control plane. It replicates core cloud workflows—including virtual compute provisioning, S3-style object storage, VPC security groups, SSH key pairs, IAM API keys, CloudWatch live telemetry, and real-time INR billing metering—inside a unified dark-mode dashboard.
🌐 Live Demo: honey-cloud-ui.vercel.app

✨ Core Cloud Features

• 🖥️ Compute Instances (EC2-Style): Launch virtual machines via a multi-step Launch Wizard (t3.micro, t3.small, t3.medium), inspect instance metadata, and manage lifecycle states (Start, Stop, Reboot, Terminate).
• 📈 CloudWatch Live Telemetry: Real-time SVG area charts streaming CPU Utilization (%), Memory (RAM %), and Network I/O (Mbps) at 2.5-second intervals.
• 🪣 Object Storage (S3-Style): Create regional storage buckets (ap-south-1), configure public/private access policies, upload files, and manage stored objects.
• 🔐 VPC Security Groups & SSH Key Pairs: Generate and download .pem private key pairs and configure inbound TCP/UDP firewall rules with CIDR block filtering (0.0.0.0/0).
• 🔑 IAM Users & Programmatic API Keys: Generate hc_live_... API keys with one-time secret key reveal, clipboard copy actions, and instant key revocation.
• 💳 Wallet & Cost Explorer (INR Metering): Prepaid INR wallet top-up system with real-time paise-level balance tracking and resource cost visibility.

🛠️ Tech Stack

• Frontend: React, Vite, Custom Dark-Mode CSS, Inline SVG Telemetry Charts
• Backend Control Plane: Java, Spring Boot, RESTful APIs
• Deployment: Vercel (Frontend), GitHub

🚀 Getting Started Locally


1. Clone the Repository

bash
git clone https://github.com
cd honey-cloud
Use code with caution.

2. Install Dependencies & Run Frontend

bash
npm install
npm run dev
Use code with caution.
The console will start at http://localhost:5173.

3. Configure Backend API (Optional)

Create a .env file in the root directory to point to your Spring Boot backend:
env
VITE_API_URL=http://localhost:8080/api/v1
Use code with caution.

👤 Author

Aathi Maduran
B.E. Computer Science and Engineering — Sathyabama Institute of Science and Technology, Chennai
• GitHub: @aathi207
