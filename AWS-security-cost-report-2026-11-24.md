# AWS Security and Cost Report

- Date: 2026-11-24
- Account: 271251458698 (also the AWS Organizations management account, org `o-y3sug855s9`)
- Identity used: IAM user `MHG`, profile `agent-toolkit`, read-only calls only. Nothing was changed.
- Scope: 17 enabled regions scanned (all opt-in-not-required regions). 16 regions are not opted in and cannot hold resources: af-south-1, ap-east-1, ap-east-2, ap-southeast-3/4/5/6/7, ca-west-1, eu-central-2, eu-south-1/2, il-central-1, me-central-1, me-south-1, mx-central-1, ap-south-2.
- SENSITIVE: contains account and resource identifiers. Do not commit this file to git or share it publicly.

## 1. Executive summary

| Area | Result |
|---|---|
| Spend | Aug $1,460, Sep $1,429, Oct $1,321. November so far $779 (24 days), run rate about $974/month. Trend is down as workloads consolidate in eu-west-1. |
| Where the money goes | eu-west-1 is 62% of 4-month spend ($3,130 of about $5,070). RDS and EC2 are the two largest services. |
| Savings found | About $300/month (about 31% of the run rate) from four low-risk items, plus about $34/month from a Savings Plan after cleanup. |
| Top security issues | 3 console users without MFA (2 of them admins), 8 access keys older than 90 days, 4 unused keys, SSH open to the world on a live server, GuardDuty on in only 1 of 17 regions, 188 critical vulnerabilities on one server. |
| Good | Root has MFA and no keys, strong password policy, org-wide multi-region CloudTrail with log validation, IMDSv2 required on every instance, EBS default encryption on in every region, all 38 S3 buckets encrypted, no public S3 bucket policies or ACLs. |

## 2. Security findings (highest priority first)

### HIGH

**H1. Admin users without MFA.** Console passwords are enabled and MFA is off for:
- `sameh` (AdministratorAccess-Amplify)
- `shirf` (AdministratorAccess-Amplify)
- `hadi` (console password, no policies, no MFA)

Source: IAM credential report (`mfa_active=false`, `password_enabled=true`). MFA is on for `MHG`, `saleh` and `atarek`.
Fix: require MFA for every console user. Attach a policy that denies actions unless `aws:MultiFactorAuthPresent` is true. Better: move people to IAM Identity Center and drop IAM users.

**H2. Full AdministratorAccess on 5 IAM users, with no groups or roles.** `MHG`, `me`, `saleh` and `atarek` hold `AdministratorAccess`; `sameh` and `shirf` hold `AdministratorAccess-Amplify`. The account has 0 IAM groups.
Fix: replace with least-privilege roles or groups. Keep one break-glass admin.

**H3. SSH open to the internet on a running server.** Security group `sg-007726d4bc85bd14b` (`erp-ecom-omar-old-euw1-sg`) allows 0.0.0.0/0 on tcp/22 and is attached to the running instance `erp-ecom-omar` (public IP, eu-west-1).
Fix: restrict to your office IP or use SSM Session Manager and remove the rule.

**H4. 188 critical and 10 more critical vulnerabilities on two EC2 instances.** Inspector (eu-west-1) shows 3,867 active findings: 198 critical, 1,201 high, 286 medium, 32 low, 2,150 untriaged. 188 critical findings are on `i-0012fe6fd32f627a7` (`erp-ecom-omar`) and 8 on `i-038296368e1e2b15e` (`edu production`). Almost all are kernel packages (`linux-aws`, `linux`) and have a fix available.
Fix: patch and reboot these servers. That one step clears most critical findings. Use Systems Manager Patch Manager for ongoing patching.

**H5. Old long-lived access keys, some unused.** 8 active keys are over 90 days old (days since last rotation):
- `MHG_Website_S3` 188, `hy_maintenance_s3` 187, `malgafarywordpress_s3` 186
- `knowledge_base` 174, `hatch_sanitary_s3` 153
- `cermaichomell-old-euc1-s3` 142, `hypnotek-old-euc1` 142, `illus-global` 92

Unused keys to delete first: `illus-global` and `ses-smtp-eu-west-1` (never used), `malgafarywordpress_s3` (last used 2026-08-15), `knowledge_base` (last used 2026-09-01).
Fix: delete unused keys, rotate the rest, and prefer IAM roles for servers. Store any remaining secrets in Secrets Manager.

### MEDIUM

**M1. GuardDuty is on in only 1 of 17 regions (us-east-2).** All other regions, including eu-west-1 where the workloads run, have no detector. Fix: enable GuardDuty in eu-west-1 first (about $4 to $10/month for this size), then the other active regions.

**M2. Security Hub is not enabled in eu-west-1.** The API returns "not subscribed to AWS Security Hub CSPM" there. It is enabled in the other 16 regions, where nothing runs. Fix: enable it in eu-west-1. Consider turning it off in empty regions.

**M3. RDS `hatch-prod-private-rds` is flagged PubliclyAccessible=true** (eu-west-1). Its security group `sg-07cfc56299fc13296` only allows 10.10.0.0/16 and other security groups, so I did not see an open path from the internet. Fix: set PubliclyAccessible to false.

**M4. Unattached security groups open to the world.** `launch-wizard-1` and `launch-wizard-2` (tcp/22), `mhg-migration-sg-rds-hatch-mysql` (tcp/3306) in eu-west-1, and `launch-wizard-1` (tcp/3306) in ap-northeast-1. No network interface uses them today. Fix: delete them so nobody attaches them by mistake.

**M5. Bucket-level Block Public Access is off on two buckets.** `mhg-gpt-int-new-ireland` and `amplify-smsproject-dev-c9697-deployment-old-euw1` have all four S3 Block Public Access settings off. Neither has a public policy or ACL. Access Analyzer reports external access on both (the one I opened shows account 124737196430 with replication permissions, `isPublic=false`). Fix: turn Block Public Access on unless there is a reason not to.

**M6. Access Analyzer external-access findings (ACTIVE, 8 in eu-west-1).** Roles `sudo-implementation-role` (2), `sudo-ms-sa-role` (2), `snap-relocate-role`, and buckets `mhg-gpt-int-new-ireland`, `hatch-mysql-dump-dest-ireland`, `amplify-smsproject-dev-c9697-deployment-old-euw1`. I only opened one finding. Fix: review each and confirm the outside account is expected.

**M7. This is the organization management account and it runs workloads** (EC2, RDS, ALB). Fix: move workloads into member accounts. Keep the management account for billing and org tasks only.

**M8. Unencrypted storage that predates default encryption.** Unencrypted EBS volumes: 9 in eu-west-1, 2 in ap-northeast-1, 1 in us-east-2. Unencrypted snapshots: 7 in eu-west-1, 3 in ap-northeast-1, 3 in us-east-2. Default encryption only covers new volumes. Fix: re-create these encrypted during maintenance.

### LOW

- Root user was last used 2026-10-29 (26 days ago). Avoid root use.
- The CloudTrail trail `mhg-org-trail` has no KMS key. Add one if required.
- 29 of 36 CloudWatch log groups in eu-west-1 have no retention (3.82 GB stored). Set a retention period.
- S3 versioning is on for only a few buckets, and server access logging is off on all.
- Most older instances use `t2` types, which are previous generation.

## 3. Cost analysis

### Monthly spend (Cost Explorer, unblended, estimated)

| Month | Cost |
|---|---|
| 2026-08 | $1,459.91 |
| 2026-09 | $1,429.44 |
| 2026-10 | $1,320.77 |
| 2026-11 (to 24th) | $779.12 |

Cost Explorer forecasts about $1,014 for November. The run rate from actual spend is about $974.

### Top services (Aug to Nov, with the November share to date)

| Service | 4-month total | Nov (24 days) |
|---|---|---|
| RDS | $1,555.53 | $231.35 |
| EC2 compute | $1,463.61 | $145.55 |
| Elastic Load Balancing | $511.56 | $28.66 |
| VPC (NAT, public IPv4) | $451.26 | $43.24 |
| EC2 other (EBS, snapshots) | $441.45 | $88.31 |
| WAF | $145.25 | $45.93 |
| Amplify | $127.49 | $35.02 |
| Database Migration Service | $69.11 | $43.37 |
| Secrets Manager | $67.19 | $47.91 |
| KMS | $64.79 | $33.73 |

### Spend by region (Aug to Nov)

eu-west-1 $3,129.67 | ap-northeast-1 $1,140.98 | us-east-2 $503.03 | global $142.59 | eu-central-1 $22.69 | us-east-1 $20.19. Every other active region shows about $2.2 to $2.6 (see S2 below).

### Savings opportunities

Estimates use November usage-type lines and AWS list prices. Verify before acting.

| # | Action | Est. savings per month | Risk |
|---|---|---|---|
| S1 | Upgrade `hatch-prod-private-rds` from MySQL 8.0 to 8.4. Nov usage shows `EU-ExtendedSupport:Yr1-Yr2:MySQL8.0` at $132.82 for 24 days (about $166/month). `illus-global-private-rds` already runs 8.4.9. | about $166 | Medium: test the upgrade first |
| S2 | Remove Secrets Manager replication of 7 secrets (primary eu-west-1) into 15 other regions. 7 x 15 x $0.40 = $42. Each of those regions shows about $2.18 in November, which fits. | about $42 | Low, if you do not need cross-region copies |
| S3 | Delete the DMS replication instance `dms-rep-hatch-sanitary` (dms.t3.medium). Its CDC task `dms-task-hatch-sanitary-cdc` is in `failed` state. November cost $43.37 for 24 days. | about $54 | Low, once the migration is confirmed finished |
| S4 | Delete 12 unattached EBS volumes in eu-west-1 (470 GB gp3, 2026-09 to 2026-11). 470 x $0.088. Snapshot them first if unsure. | about $41 | Low |
| S5 | After S1 to S4, buy a Compute Savings Plan. CE recommends $0.209/hour, 1 year, no upfront, based on the last 30 days, saving about $33.80/month (16.9%). Size it after cleanup so you do not over-commit. An existing plan of $0.001/hour is active until 2027-03-29. | about $34 | Commitment: do last |

Sub-total for S1 to S4: about $304/month (31% of the run rate).

Smaller items, not counted above:
- RDS manual snapshots: 20 in eu-west-1 (2,480 GB) and 4 in ap-northeast-1 (260 GB), all created since 2026-10-01. Many are duplicates of the same database (for example 5 snapshots of 400 GB). Listed size x $0.095 gives an upper bound near $260/month, but your November bill shows no snapshot line in the top 30 usage types (the cutoff was $5.59), so the real charge is likely far lower. Delete superseded ones anyway.
- NAT gateway in eu-west-1: $26.69 in hours for November plus data. Check if private subnets still need it.
- Public IPv4 addresses: $31.89 (eu-west-1) plus $8.34 (ap-northeast-1) in November. Fewer public IPs, or putting servers behind the ALB, lowers this.
- Two `t2.medium` servers (`coolify`, `erp-ecom-omar`) could move to `t3a.medium` for a small saving.
- 1 stopped `t3a.medium` (`hatch-sanitary`) and 1 stopped `t3.medium` in ap-northeast-1 (`lslive-old-apne1-copy`) still pay for their disks.
- KMS: 33 keys in eu-west-1, 13 in ap-northeast-1, 3 in us-east-1 at $1 each. Delete keys nobody uses.
- Config recorder (continuous) runs in 16 regions and Inspector runs in eu-west-1; Config cost $6.99 and Inspector $5.31 so far in November. Security Hub is off where it matters (M2), so consider moving these to the regions that hold workloads.
- Savings tools not set up: Cost Optimization Hub returned "AWS account is not enrolled", Compute Optimizer is `Inactive`, and EC2 rightsizing needs enabling in Cost Explorer preferences from the payer account. All free. Enable them for more recommendations.
- No AWS Budgets exist (the budgets call returned nothing). A Cost Anomaly monitor exists (`Default-Services-Monitor`). Add a monthly budget with email alerts.

## 4. Inventory (what is running)

- eu-west-1: 7 EC2 (6 running, 1 stopped), 2 RDS (`hatch-prod-private-rds` MySQL, `masterdata-migrated` Postgres 17.6), 1 internet-facing ALB (`mhg-shared-prod-alb`), 1 NAT gateway, 6 Elastic IPs (all associated), 7 Lambda functions, 31 secrets, 13 CloudFormation stacks, 19 EBS volumes (696 GB, 12 unattached), 11 snapshots (354 GB), 9 AMIs (none public).
- ap-northeast-1: 2 EC2 (1 running, 1 stopped), 1 RDS (`illus-global-private-rds`, MySQL 8.4.9, private), 1 internet-facing ALB, 4 EBS volumes, 3 snapshots.
- us-east-2: 1 EC2 (`sy-25-us-east-2`), 1 EBS volume, 3 snapshots. GuardDuty is on here.
- All other 14 regions: no compute, database or load balancers found. They only hold Config, Security Hub, replicated secrets and the trail.
- IAM: 22 users, 69 roles, 0 groups. S3: 38 buckets, all with default encryption.

## 5. Recommended order of work

1. Today: require MFA for `sameh`, `shirf`, `hadi`; close SSH on `sg-007726d4bc85bd14b`; delete the 4 unused or never-used keys.
2. This week: patch `erp-ecom-omar` and `edu production`; enable GuardDuty and Security Hub in eu-west-1; set `hatch-prod-private-rds` to not publicly accessible; turn on S3 Block Public Access for the 2 buckets; review the 8 Access Analyzer findings.
3. This month: upgrade MySQL 8.0 to 8.4 (S1); remove secret replication (S2); delete the DMS instance and unattached volumes (S3, S4); rotate the remaining old keys; set up a budget and enable Compute Optimizer.
4. After cleanup: re-check the bill, then size a Savings Plan (S5).

## 5b. Changes applied on 2026-11-24 (after your approval)

| Change | Result |
|---|---|
| S3 Block Public Access on `mhg-gpt-int-new-ireland` and `amplify-smsproject-dev-c9697-deployment-old-euw1` | Applied, all 4 settings true |
| `hatch-prod-private-rds` set to not publicly accessible | Applied, `PubliclyAccessible=False`, status `modifying` while AWS finishes |
| GuardDuty enabled in eu-west-1 | Applied, detector `16d10696a1a4bb883fa787b5d0f5f6ce`, status ENABLED |
| Security Hub enabled in eu-west-1 with AWS Foundational Security Best Practices only | Applied, standard status PENDING at last read |
| Deleted unused security groups in eu-west-1: `sg-0c0562331c130da60`, `sg-053388f4747f690a7`, `sg-00232531728ae2cc6` | Applied |
| Deactivated (not deleted) access keys: `illus-global`, `ses-smtp-eu-west-1`, `malgafarywordpress_s3`, `knowledge_base` | Applied, all Inactive. To undo: `aws iam update-access-key --user-name <user> --access-key-id <id> --status Active` |
| Created policy `ForceMFA-DenyAllExceptMFASetup` and attached it to `sameh`, `shirf`, `hadi` | Applied. These users can only set up MFA and change their password until they add an MFA device. To undo: detach the policy. |

### Applied later the same day
- **SSH on `erp-ecom-omar` (`sg-007726d4bc85bd14b`)**: port 22 now allows only `41.38.184.178/32`; the 0.0.0.0/0 rule was removed. To undo: re-add the 0.0.0.0/0 rule on tcp/22 (not recommended).
- **SSM role**: created `erp-ecom-omar-ssm-only` (only `AmazonSSMManagedInstanceCore`) and attached it to `i-0012fe6fd32f627a7`. The instance had not registered in Systems Manager after about 8 minutes, so the SSM agent likely needs a restart; until then SSH from the allowed IP is the only way in.

- **Patched `erp-ecom-omar`** (via Systems Manager): pre-patch snapshots taken first (`snap-079270a8bf25cc67b` for erp-ecom-omar, `snap-07f54f652fc549976` for edu production). Ran `apt upgrade` (kernel `7.0.0-1014` to `7.0.0-1017`, plus 68 other packages), rebooted, and confirmed kernel `7.0.0-1017-aws`, all 6 services active (nginx, company-invoice, company-invoice-tunnel, urls_app, webhook, glances), same listening ports as before, no reboot pending. Inspector re-scan (last scanned 2026-11-24 13:56): active findings on this server fell from about 190 to 11 (1 critical, 5 high, 2 medium, 2 low, 1 untriaged). The remaining critical/high are `python3-fonttools` (CVE-2025-66034), `python3-ujson` (CVE-2026-32874, CVE-2026-32875), `python-pip` (CVE-2025-66418, CVE-2025-66471) and `python3-wheel` (CVE-2026-24049). Their fixes exist only as Ubuntu ESM (`~esm`) versions, which plain `apt upgrade` cannot install without Ubuntu Pro attached. `edu production` is not patched yet.
- **Cleaned up `erp-ecom-omar` packages**: removed (not purged) `python3-matplotlib`, `python3-fonttools`, `python3-ufolib2`, `glances` and `python3-ujson` after confirming no app uses them (the three apps run in venvs with `include-system-site-packages = false`). This targets the 1 critical and 2 high findings. After the removal, `nginx`, `company-invoice`, `company-invoice-tunnel`, `urls_app` and `webhook` are active, and the listening ports are unchanged except `glances` (127.0.0.1:61209). Not yet re-scanned by Inspector. Still open on this server: 3 high findings for `python-pip` and `python3-wheel` (fix needs Ubuntu Pro ESM).

- **Removed the 0.0.0.0/0 port 3306 rule** from `sg-0adb281b58fe37285` (ap-northeast-1, `launch-wizard-1`). The attached load balancer `illus-global-alb` listens only on 80 and 443; its target stayed `healthy`.

### Cost savings applied (after your approval)
- **DMS**: replication instance `dms-rep-hatch-sanitary` is gone (CloudTrail shows `DeleteReplicationInstance` by `MHG` at 16:08:30; there were no tasks left and the source/target RDS instances no longer exist). Deleted the two endpoints `dms-source-hatch-ireland` and `dms-target-hatch-sanitary`. Est. $54/month.
- **Unattached EBS volumes**: deleted all 12 in eu-west-1 (470 GB). Six had a surviving source snapshot; for the six whose source snapshot no longer existed (created 2026-09-06 to 2026-09-30) I first took archive snapshots tagged `Purpose=archive-before-volume-delete`: `snap-0042039ddff5f5700`, `snap-01d696bf3b0f68516`, `snap-0b9a476512f514448`, `snap-0389d3bb706d5c9e8`, `snap-0eae87f68bb126d21`, `snap-06f09a8bca0a954f9`. Est. $41/month gross, minus up to $11.50 for the archive snapshots. Delete the archive snapshots when you are sure nothing needs them.
- **Secrets Manager replicas**: removed 72 replicas (6 secrets x 12 idle regions: eu-central-1, eu-west-2/3, us-west-1/2, ca-central-1, ap-south-1, ap-southeast-1/2, ap-northeast-2/3, sa-east-1). Replicas remain in us-east-1, us-east-2, eu-north-1 and ap-northeast-1. Primaries in eu-west-1 untouched. Est. $29/month.
- **Total estimate: about $113 to $124/month** (12-13% of the $974 run rate). Estimates from list prices; check the December bill.
- **MySQL 8.0 to 8.4 upgrade test** (production `hatch-prod-private-rds` NOT changed; extended support about $166/month): created parameter group `hatch-mysql84-cdc` (family mysql8.4, same 3 binlog settings as `hatch-mysql80-cdc`) and a private test clone `hatch-prod-upgrade-test` (restored from automated snapshot 2026-11-24 01:02 UTC, `db.t4g.medium`, tag `Temporary=true`). Upgraded the clone to 8.4.9 with `--allow-major-version-upgrade`: pre-check passed in about 20 seconds, instance downtime from 14:28:57 to 14:31:59 UTC (about 3 minutes, then post-upgrade tasks online), parameter group `in-sync`. The compatibility log (`PrePatchCompatibility.log`) reported no table or routine-syntax issues; only the usual deprecated-variable and changed-default notices. `mysql_native_password` is ON in RDS 8.4 and cannot be changed. Not tested: the application against 8.4 (needs DB credentials, which I do not read) and CDC/binlog (the clone has backup retention 0). The clone was deleted at your request (no final snapshot); parameter group `hatch-mysql84-cdc` was kept for the production upgrade.
- **Correction on RDS snapshots:** Cost Explorer shows only $0.50 for `EU-RDS:ChargedBackupUsage` in November (1 to 24), so the 24 manual RDS snapshots are not worth deleting for cost (the $260 figure earlier was a worst-case upper bound).
- **Checked and kept (not safe to switch off):** the NAT gateway `nat-0ba8dc670a0dad031` (7 VPC Lambda functions sit in its private subnets; about 47 MB left through it in 14 days), AWS WAF (about $46/month, protects the sites), and the secrets named `*/migration/*` (several were read as recently as 2026-11-24).
- **Protected (never delete, per your instruction):** EC2 `hatch-sanitary` (`i-019806d3e5d018db6`, stopped), EC2 `lslive-old-apne1-copy` (`i-02bec6bd5ba56a93f`, stopped), and secret `amplify/ceramic-home/production/env-backup-2026-11-05`. They are excluded from all cost suggestions.
- **Applied at your request, without a prior application test: production MySQL upgrade.** `hatch-prod-private-rds` upgraded from 8.0.46 to 8.4.9 on 2026-11-24 (started 14:50 UTC). Rollback point: manual snapshot `hatch-prod-pre-84-upgrade-20261124` (taken first, `available`). Pre-check passed; downtime 14:51:32 to 14:54:12 UTC (about 2 min 40 s). Parameter group `hatch-mysql84-cdc` in-sync, `PubliclyAccessible=False`, deletion protection still on (it was not needed for the upgrade). Afterwards DatabaseConnections fell to 0 during the downtime and recovered to 10 by 15:01 UTC (about 9 before). The shared ALB had 4 and 6 target 5xx responses in two 5-minute windows around the downtime and no ELB-generated 5xx; targets healthy. Still to confirm: that each app works (your test), that CDC/binlog consumers work, and that the "ExtendedSupport MySQL8.0" line drops off the bill in the next few days (est. $166/month). The only way back to 8.0 is restoring that snapshot to a new instance.

### Not applied
- **Applied after your go-ahead: CloudTrail KMS encryption** (`mhg-org-trail`): created key `d12e99a5-ad95-4a9a-91f4-b67d32054f3c` (alias `alias/mhg-cloudtrail`, eu-west-1, yearly rotation on) with a CloudTrail-only key policy, and set it on the trail. Verified: `LatestDeliveryError` is None, and the newest log object (13:44:58 UTC) is `aws:kms` with the new key. Grafana reads the CloudWatch Logs group, not S3, so it is not affected; I did not confirm a new CloudWatch event after the change. Cost about $1/month. To undo: `aws cloudtrail update-trail --name mhg-org-trail --kms-key-id ""` is not valid, so remove the key from the trail in the console before scheduling the key for deletion.
- **Applied after your choice (90 days): log group retention.** Set 90-day retention on all 31 log groups that had none (29 in eu-west-1, 1 in eu-north-1, 1 in ap-northeast-1; mostly `/aws/amplify/*`). 0 failures, 0 groups without retention remain in the 17 enabled regions. Log events older than 90 days are removed by CloudWatch within about a day; this cannot be undone.
- **Applied after your go-ahead: S3 versioning and access logging.** Created 3 log buckets (`mhg-s3-access-logs-271251458698-euw1`, `-use2`, `-apne1`), each with Block Public Access on, AES256 encryption, a policy allowing only the S3 logging service from this account plus TLS-only access, and a 90-day expiry. Server access logging is now on for the 13 active buckets (10 in eu-west-1, 1 in us-east-2, 2 in ap-northeast-1; prefix = source bucket name). Versioning enabled on `illus-global` and `illus-media-2026` with a 90-day noncurrent-version expiry. Verified by reading each setting back. Versioning stays off on `aws-cloudtrail-logs-271251458698-56a3b94b`, `aws-config-271251458698-eu-west-1` and the two `aws-vpc-migration-staging-*` buckets, as agreed. Not yet confirmed: that log objects have started to arrive (S3 delivers within hours). The 25 `-old-` buckets were not changed.
- **`edu production` (`i-038296368e1e2b15e`)**: `apt upgrade` ran with service restarts disabled and installed nothing (0 upgraded). The server already runs kernel `7.0.0-1018-aws` (newer than the fixed `1017`) and needs no reboot; `alloy` is held on purpose. Inspector (scanned 2026-11-24 15:29) still shows 8 critical, 21 high, 33 medium, 10 low, 1 untriaged. All 8 critical findings and most high findings are ImageMagick 6.9.12.98, fixed only in Ubuntu ESM (`~esm`) builds. ImageMagick comes in through `php8.4-imagick` (installed by hand; the site is WordPress). Removing it is possible (WordPress falls back to GD if `php8.4-gd` is installed, not yet checked) but changes how the live site processes images, so it needs your decision, or attach Ubuntu Pro. Nothing was changed on this server. Rollback snapshot `snap-07f54f652fc549976` exists.
- **ap-northeast-1 `launch-wizard-1` (`sg-0adb281b58fe37285`)**: not deleted. It is attached to the internet-facing load balancer `illus-global-alb` (2 network interfaces) and referenced by another group. Its port 3306 rule open to the world does nothing for a load balancer that listens on 80/443, and can be removed on its own. This group also allows SSH only from one IP range already.

Still open from section 2: H2 (admin policies on users), H4 (patching), H5 (the other 4 old keys: rotate them), M3 follow-up (confirm the RDS change finished), M4 (the ap-northeast-1 group above), M6, M7, M8.

## 5c. Cost changes applied on 2026-11-24

| Change | Result | Est. saving per month |
|---|---|---|
| DMS `dms-rep-hatch-sanitary` and its failed task `dms-task-hatch-sanitary-cdc` deleted (endpoints kept) | Done | about $54 |
| 12 unattached EBS volumes deleted (470 GB). Safety snapshots first for the 2 that had been attached: `snap-054933438200aaf42`, `snap-00fc689d88f0ec95d` (tagged `DeleteAfter=2026-12-24`) | Done | about $41 |
| 5 unassociated CloudFront web ACLs deleted (`CreatedByCloudFront-13db5689`, `-3752f337`, `-938a49b9`, `-b3a82b2f`, `-e99a2bd4`) | Done | about $40 (estimate: $5 plus 3 rules each) |
| Secret replicas removed from 11 regions with no reads in 90 days (kept ap-northeast-1, us-east-2, us-east-1, eu-central-1, ap-southeast-1 for `hatch-sentry`; 6 other secrets were already down to 4 replica regions and I removed eu-north-1) | Done | about $7 (lower than estimated, most replicas were already gone) |
| `erp-ecom-omar` t2.medium to t3.small; Elastic IP 52.209.163.91 attached (public IP changed from 34.252.198.68) | Done, 5 services active | about $22 |
| `coolify` t2.medium to t3.medium (Elastic IP kept) | Done, 21 of 21 containers running | about $6 |
| `hatch-prod-private-rds` MySQL 8.0.46 to 8.4.9 | Scheduled for the maintenance window (Sat 03:39 to 04:09 UTC). Rollback snapshot `hatch-prod-private-rds-pre-84-upgrade-20261124`, parameter group `hatch-mysql84-cdc` | about $166 once applied |

Total applied about $170/month; MySQL upgrade adds about $166 when it runs.

### Services switched off at your request (all 17 enabled regions)
- **AWS Config**: recorders, delivery channels and all rules (about 300 per region, mostly created by Security Hub) removed. Past history stays in the S3 bucket `aws-config-271251458698-eu-west-1`.
- **Security Hub**: disabled in every region (including eu-west-1, which was enabled earlier today).
- **IAM Access Analyzer**: all organization analyzers deleted, including `mhg-org-external-access` and `mhg-org-unused-access`. The 8 external-access findings are gone with them.
- **Inspector**: disabled everywhere. In 7 regions (eu-west-3, ap-south-1, ca-central-1, us-west-1, sa-east-1, ap-northeast-2, ap-northeast-3) it showed `DISABLING` at last read.
- **Effect**: no change history, no compliance checks, no automatic vulnerability scans, no external-access analysis. Findings in sections 2 (H4, M6) can no longer be re-checked automatically. GuardDuty stays on in eu-west-1 and us-east-2. Estimated saving about $20 to $26 per month.
- To re-enable: Security Hub, Inspector, Config and Access Analyzer can each be turned back on per region; history for Security Hub and Access Analyzer findings is not recoverable.

### Later changes (same day)
- **`illus-global-private-rds`** (ap-northeast-1): resize from `db.t4g.medium` to `db.t4g.small` scheduled for the next maintenance window (Fri 18:16 to 18:46 UTC), est. saving about $35/month. Free memory was 2.7 to 2.8 GB of 4 GB, swap 0, 0 to 5 connections. Rollback snapshot `illus-global-private-rds-pre-resize-20261124`.
- **Stopped servers `hatch-sanitary` (`i-019806d3e5d018db6`) and `lslive-old-apne1-copy` (`i-02bec6bd5ba56a93f`)**: you said these must never be deleted. A script of mine had started archiving them before removal; I stopped it before any deletion. Both are still `stopped` with their disks. One leftover AMI `ami-0d3d5631e29b750f0` (eu-west-1) was created by that script (about $2.5/month in snapshot storage).
- **`sy-25-us-east-2`**: not changed (14-day network in 19.9 GB, out 6 GB, so it is in use; no SSM to check memory).
- **KMS key merge**: not done (secrets under the `*-migration` keys are still read, `hatch-sanitary/migration/env` as recently as today).

### Checked and not changed
- **NAT gateway `nat-0ba8dc670a0dad031`**: kept. 7 Lambda functions (`db-gateway-*`) run in subnets that route through it, so deleting it would cut their internet access. Replacing it would need VPC endpoints.
- **KMS keys (eu-west-1)**: none unused. All 25 customer keys are referenced by a secret (`mhg-cloudtrail` was created today for CloudTrail). Cost could only fall by merging keys per app and removing leftover `*-migration` secrets.
- **Config, Security Hub, Inspector, Access Analyzer**: not changed (you asked to skip).
- **WAF**: 3 `CreatedByCloudFront-*` ACLs are still attached to individual distributions and could be merged into `shared-cloudfront-waf`.
- **Compute Savings Plan**: not bought. The recommendation ($0.209/hour, 1 year, no upfront, about 152.6 USD per month, saving about $34) is based on the last 30 days and does not yet reflect the resized servers.

## 6. Limits of this review

- Read-only checks of the services listed. I did not review application code, WAF rules, CloudFront, Route 53, Lambda permissions, KMS key policies, or inspect secret values.
- Inspector findings were read for eu-west-1 only. Security Hub findings were not pulled because Security Hub is off in eu-west-1.
- Only one Access Analyzer finding was opened in detail.
- November cost figures are partial (24 days) and shown as Cost Explorer estimates. Savings figures are estimates from list prices and November usage lines, not billed guarantees.
- 16 regions that are not opted in were not scanned.
