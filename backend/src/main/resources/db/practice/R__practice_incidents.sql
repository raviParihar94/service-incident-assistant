-- Made by scripts/make-practice-data.mjs from the files in "practice". Do not edit it by hand.
-- SIM-023-4 is the fourth incident of problem 23. Incidents with the same middle number describe the same problem.
CREATE TEMP TABLE practice (type TEXT, ticket_no TEXT, title TEXT, clean_text TEXT, status TEXT, solution TEXT, steps TEXT, day DATE) ON COMMIT DROP;
INSERT INTO practice VALUES
('IRN / e-invoice', 'SIM-001-1', 'irn not generated gstin invalid message', 'irn not generated gstin invalid message', 'Resolved', 'Corrected the customer GSTIN in the customer master and generated the IRN again.', 'Opened the invoice
Saw the message that the GSTIN is not valid
Checked the GSTIN on the certificate of the customer
Corrected it in the customer master
Generated the IRN again', '2026-09-01'),
('IRN / e-invoice', 'SIM-001-2', 'e-invoice failed because customer gst number is wrong', 'e-invoice failed because customer gst number is wrong', 'Closed', 'Corrected the customer GSTIN in the customer master and generated the IRN again.', 'Opened the invoice
Saw the message that the GSTIN is not valid
Checked the GSTIN on the certificate of the customer
Corrected it in the customer master
Generated the IRN again', '2026-09-20'),
('IRN / e-invoice', 'SIM-001-3', 'invalid gstin error while making irn', 'invalid gstin error while making irn', 'Resolved', 'Corrected the customer GSTIN in the customer master and generated the IRN again.', 'Opened the invoice
Saw the message that the GSTIN is not valid
Checked the GSTIN on the certificate of the customer
Corrected it in the customer master
Generated the IRN again', '2026-10-09'),
('IRN / e-invoice', 'SIM-001-4', 'irn error 3028 gstin not present', 'irn error 3028 gstin not present', 'Closed', 'Corrected the customer GSTIN in the customer master and generated the IRN again.', 'Opened the invoice
Saw the message that the GSTIN is not valid
Checked the GSTIN on the certificate of the customer
Corrected it in the customer master
Generated the IRN again', '2026-10-28'),
('IRN / e-invoice', 'SIM-001-5', 'customer gstin inactive so e invoice not created', 'customer gstin inactive so e invoice not created', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-16'),
('IRN / e-invoice', 'SIM-002-1', 'irn not made pin code missing', 'irn not made pin code missing', 'Resolved', 'Entered the missing address and pin code of the customer and generated the IRN again.', 'Opened the invoice
Saw that address and pin code are required
Entered them in the customer master
Generated the IRN again', '2026-09-08'),
('IRN / e-invoice', 'SIM-002-2', 'e-invoice error address of buyer is required', 'e-invoice error address of buyer is required', 'Closed', 'Entered the missing address and pin code of the customer and generated the IRN again.', 'Opened the invoice
Saw that address and pin code are required
Entered them in the customer master
Generated the IRN again', '2026-09-27'),
('IRN / e-invoice', 'SIM-002-3', 'irn failed customer address is blank', 'irn failed customer address is blank', 'Resolved', 'Entered the missing address and pin code of the customer and generated the IRN again.', 'Opened the invoice
Saw that address and pin code are required
Entered them in the customer master
Generated the IRN again', '2026-10-16'),
('IRN / e-invoice', 'SIM-002-4', 'pin code and state not matching in e-invoice', 'pin code and state not matching in e-invoice', 'Closed', 'Entered the missing address and pin code of the customer and generated the IRN again.', 'Opened the invoice
Saw that address and pin code are required
Entered them in the customer master
Generated the IRN again', '2026-11-04'),
('IRN / e-invoice', 'SIM-002-5', 'irn not coming because party address incomplete', 'irn not coming because party address incomplete', 'Resolved', 'Entered the missing address and pin code of the customer and generated the IRN again.', 'Opened the invoice
Saw that address and pin code are required
Entered them in the customer master
Generated the IRN again', '2026-11-23'),
('IRN / e-invoice', 'SIM-003-1', 'duplicate irn error 2150', 'duplicate irn error 2150', 'Resolved', 'Fetched the existing IRN from the portal instead of generating a new one.', 'Opened the e-invoice list
Saw the message duplicate IRN
Selected Get IRN by document number
Saved the number on the invoice', '2026-09-15'),
('IRN / e-invoice', 'SIM-003-2', 'irn already generated but not showing in our invoice', 'irn already generated but not showing in our invoice', 'Closed', 'Fetched the existing IRN from the portal instead of generating a new one.', 'Opened the e-invoice list
Saw the message duplicate IRN
Selected Get IRN by document number
Saved the number on the invoice', '2026-10-04'),
('IRN / e-invoice', 'SIM-003-3', 'portal says irn exists but bill has no number', 'portal says irn exists but invoice has no number', 'Resolved', 'Fetched the existing IRN from the portal instead of generating a new one.', 'Opened the e-invoice list
Saw the message duplicate IRN
Selected Get IRN by document number
Saved the number on the invoice', '2026-10-23'),
('IRN / e-invoice', 'SIM-003-4', 'pressed generate two times now duplicate irn message', 'pressed generate two times now duplicate irn message', 'Closed', 'Fetched the existing IRN from the portal instead of generating a new one.', 'Opened the e-invoice list
Saw the message duplicate IRN
Selected Get IRN by document number
Saved the number on the invoice', '2026-11-11'),
('IRN / e-invoice', 'SIM-003-5', 'irn is made on portal but not updated in system', 'irn is made on portal but not updated in system', 'Resolved', 'Fetched the existing IRN from the portal instead of generating a new one.', 'Opened the e-invoice list
Saw the message duplicate IRN
Selected Get IRN by document number
Saved the number on the invoice', '2026-09-03'),
('IRN / e-invoice', 'SIM-004-1', 'irn cancel not happening after one day', 'irn cancel not happening after one day', 'Resolved', 'Made a credit note, because the 24 hours for a cancellation were over.', 'Opened the e-invoice list
Tried to cancel the IRN
Saw that 24 hours are over
Made a credit note for the full amount
Made a new invoice', '2026-09-22'),
('IRN / e-invoice', 'SIM-004-2', 'unable to cancel e-invoice time limit over', 'unable to cancel e-invoice time limit over', 'Closed', 'Made a credit note, because the 24 hours for a cancellation were over.', 'Opened the e-invoice list
Tried to cancel the IRN
Saw that 24 hours are over
Made a credit note for the full amount
Made a new invoice', '2026-10-11'),
('IRN / e-invoice', 'SIM-004-3', 'irn cancel button disabled for yesterday bill', 'irn cancel button disabled for yesterday invoice', 'Resolved', 'Made a credit note, because the 24 hours for a cancellation were over.', 'Opened the e-invoice list
Tried to cancel the IRN
Saw that 24 hours are over
Made a credit note for the full amount
Made a new invoice', '2026-10-30'),
('IRN / e-invoice', 'SIM-004-4', 'want to cancel irn 24 hours crossed', 'want to cancel irn 24 hours crossed', 'Closed', 'Made a credit note, because the 24 hours for a cancellation were over.', 'Opened the e-invoice list
Tried to cancel the IRN
Saw that 24 hours are over
Made a credit note for the full amount
Made a new invoice', '2026-11-18'),
('IRN / e-invoice', 'SIM-004-5', 'e-invoice cancellation rejected by portal', 'e-invoice cancellation rejected by portal', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-10'),
('IRN / e-invoice', 'SIM-005-1', 'qr code not printing on invoice', 'qr code not printing on invoice', 'Resolved', 'Opened the invoice again and printed it with the e-invoice format, which has the QR code.', 'Opened print invoice
Saw that the old print format was selected
Selected the e-invoice format
Printed again', '2026-09-29'),
('IRN / e-invoice', 'SIM-005-2', 'irn is there but qr missing in print', 'irn is there but qr missing in print', 'Closed', 'Opened the invoice again and printed it with the e-invoice format, which has the QR code.', 'Opened print invoice
Saw that the old print format was selected
Selected the e-invoice format
Printed again', '2026-10-18'),
('IRN / e-invoice', 'SIM-005-3', 'e-invoice print has no qr code', 'e-invoice print has no qr code', 'Resolved', 'Opened the invoice again and printed it with the e-invoice format, which has the QR code.', 'Opened print invoice
Saw that the old print format was selected
Selected the e-invoice format
Printed again', '2026-11-06'),
('IRN / e-invoice', 'SIM-005-4', 'signed qr not coming on customer copy', 'signed qr not coming on customer copy', 'Closed', 'Opened the invoice again and printed it with the e-invoice format, which has the QR code.', 'Opened print invoice
Saw that the old print format was selected
Selected the e-invoice format
Printed again', '2026-11-25'),
('IRN / e-invoice', 'SIM-005-5', 'barcode of e-invoice is not visible in bill print', 'barcode of e-invoice is not visible in invoice print', 'Resolved', 'Opened the invoice again and printed it with the e-invoice format, which has the QR code.', 'Opened print invoice
Saw that the old print format was selected
Selected the e-invoice format
Printed again', '2026-09-17'),
('IRN / e-invoice', 'SIM-006-1', 'irn error hsn code not valid', 'irn error hsn code not valid', 'Resolved', 'Entered the correct HSN code for the part and generated the IRN again.', 'Opened the invoice
Saw the message invalid HSN code
Opened the item master
Entered the correct HSN code
Generated the IRN again', '2026-10-06'),
('IRN / e-invoice', 'SIM-006-2', 'e-invoice failed hsn missing for one part', 'e-invoice failed hsn missing for one part', 'Closed', 'Entered the correct HSN code for the part and generated the IRN again.', 'Opened the invoice
Saw the message invalid HSN code
Opened the item master
Entered the correct HSN code
Generated the IRN again', '2026-10-25'),
('IRN / e-invoice', 'SIM-006-3', 'invalid hsn message in e invoice', 'invalid hsn message in e invoice', 'Resolved', 'Entered the correct HSN code for the part and generated the IRN again.', 'Opened the invoice
Saw the message invalid HSN code
Opened the item master
Entered the correct HSN code
Generated the IRN again', '2026-11-13'),
('IRN / e-invoice', 'SIM-006-4', 'irn not generated because labour sac code is wrong', 'irn not generated because labour sac code is wrong', 'Closed', 'Entered the correct HSN code for the part and generated the IRN again.', 'Opened the invoice
Saw the message invalid HSN code
Opened the item master
Entered the correct HSN code
Generated the IRN again', '2026-09-05'),
('IRN / e-invoice', 'SIM-006-5', 'hsn code of item has less digits irn rejected', 'hsn code of item has less digits irn rejected', 'Resolved', 'Entered the correct HSN code for the part and generated the IRN again.', 'Opened the invoice
Saw the message invalid HSN code
Opened the item master
Entered the correct HSN code
Generated the IRN again', '2026-09-24'),
('IRN / e-invoice', 'SIM-007-1', 'irn not generating for any bill today', 'irn not generating for any invoice today', 'Resolved', 'Entered the new password of the e-invoice user in the settings.', 'Opened e-invoice settings
Saw that the portal login failed
Entered the new API password
Tested the connection
Generated the pending IRN', '2026-10-13'),
('IRN / e-invoice', 'SIM-007-2', 'e-invoice portal login failed', 'e-invoice portal login failed', 'Closed', 'Entered the new password of the e-invoice user in the settings.', 'Opened e-invoice settings
Saw that the portal login failed
Entered the new API password
Tested the connection
Generated the pending IRN', '2026-11-01'),
('IRN / e-invoice', 'SIM-007-3', 'all e invoices are pending since morning', 'all e invoices are pending since morning', 'Resolved', 'Entered the new password of the e-invoice user in the settings.', 'Opened e-invoice settings
Saw that the portal login failed
Entered the new API password
Tested the connection
Generated the pending IRN', '2026-11-20'),
('IRN / e-invoice', 'SIM-007-4', 'irn token expired error', 'irn token expired error', 'Closed', 'Entered the new password of the e-invoice user in the settings.', 'Opened e-invoice settings
Saw that the portal login failed
Entered the new API password
Tested the connection
Generated the pending IRN', '2026-09-12'),
('IRN / e-invoice', 'SIM-007-5', 'e-invoice connection authentication failed', 'e-invoice connection authentication failed', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-01'),
('E-way bill', 'SIM-008-1', 'eway bill error vehicle number format invalid', 'eway invoice error vehicle number format invalid', 'Resolved', 'Entered the vehicle number without spaces and generated the e-way bill again.', 'Opened the e-way bill screen
Saw that the vehicle number format is wrong
Entered it without spaces
Generated it again', '2026-10-20'),
('E-way bill', 'SIM-008-2', 'e-way bill not generated vehicle no wrong', 'e-way invoice not generated vehicle no wrong', 'Closed', 'Entered the vehicle number without spaces and generated the e-way bill again.', 'Opened the e-way bill screen
Saw that the vehicle number format is wrong
Entered it without spaces
Generated it again', '2026-11-08'),
('E-way bill', 'SIM-008-3', 'transport vehicle number not accepting in eway bill', 'transport vehicle number not accepting in eway invoice', 'Resolved', 'Entered the vehicle number without spaces and generated the e-way bill again.', 'Opened the e-way bill screen
Saw that the vehicle number format is wrong
Entered it without spaces
Generated it again', '2026-11-27'),
('E-way bill', 'SIM-008-4', 'e way bill rejecting truck number', 'e way invoice rejecting truck number', 'Closed', 'Entered the vehicle number without spaces and generated the e-way bill again.', 'Opened the e-way bill screen
Saw that the vehicle number format is wrong
Entered it without spaces
Generated it again', '2026-09-19'),
('E-way bill', 'SIM-008-5', 'vehicle no invalid for e-way bill of parts transfer', 'vehicle no invalid for e-way invoice of parts transfer', 'Resolved', 'Entered the vehicle number without spaces and generated the e-way bill again.', 'Opened the e-way bill screen
Saw that the vehicle number format is wrong
Entered it without spaces
Generated it again', '2026-10-08'),
('E-way bill', 'SIM-009-1', 'eway bill distance error between pin codes', 'eway invoice distance error between pin codes', 'Resolved', 'Entered the actual distance between the two pin codes and generated the e-way bill again.', 'Opened the e-way bill screen
Saw the message about the distance
Checked the pin codes of both branches
Entered the actual distance
Generated it again', '2026-10-27'),
('E-way bill', 'SIM-009-2', 'e-way bill not generated distance is zero', 'e-way invoice not generated distance is zero', 'Closed', 'Entered the actual distance between the two pin codes and generated the e-way bill again.', 'Opened the e-way bill screen
Saw the message about the distance
Checked the pin codes of both branches
Entered the actual distance
Generated it again', '2026-11-15'),
('E-way bill', 'SIM-009-3', 'distance not matching in eway bill', 'distance not matching in eway invoice', 'Resolved', 'Entered the actual distance between the two pin codes and generated the e-way bill again.', 'Opened the e-way bill screen
Saw the message about the distance
Checked the pin codes of both branches
Entered the actual distance
Generated it again', '2026-09-07'),
('E-way bill', 'SIM-009-4', 'e way bill says distance is more than allowed', 'e way invoice says distance is more than allowed', 'Closed', 'Entered the actual distance between the two pin codes and generated the e-way bill again.', 'Opened the e-way bill screen
Saw the message about the distance
Checked the pin codes of both branches
Entered the actual distance
Generated it again', '2026-09-26'),
('E-way bill', 'SIM-009-5', 'approx distance required error in eway bill', 'approx distance required error in eway invoice', 'Resolved', 'Entered the actual distance between the two pin codes and generated the e-way bill again.', 'Opened the e-way bill screen
Saw the message about the distance
Checked the pin codes of both branches
Entered the actual distance
Generated it again', '2026-10-15'),
('E-way bill', 'SIM-010-1', 'eway bill expired while vehicle on road', 'eway invoice expired while vehicle on road', 'Resolved', 'Extended the validity with the reason and the present place of the vehicle.', 'Opened the e-way bill
Saw that it expires today
Selected Extend validity
Entered reason and present place
Printed the new one', '2026-11-03'),
('E-way bill', 'SIM-010-2', 'how to extend e-way bill validity', 'how to extend e-way invoice validity', 'Closed', 'Extended the validity with the reason and the present place of the vehicle.', 'Opened the e-way bill
Saw that it expires today
Selected Extend validity
Entered reason and present place
Printed the new one', '2026-11-22'),
('E-way bill', 'SIM-010-3', 'e-way bill date over but parts not reached', 'e-way invoice date over but parts not reached', 'Resolved', 'Extended the validity with the reason and the present place of the vehicle.', 'Opened the e-way bill
Saw that it expires today
Selected Extend validity
Entered reason and present place
Printed the new one', '2026-09-14'),
('E-way bill', 'SIM-010-4', 'way bill validity finished due to breakdown', 'way invoice validity finished due to breakdown', 'Closed', 'Extended the validity with the reason and the present place of the vehicle.', 'Opened the e-way bill
Saw that it expires today
Selected Extend validity
Entered reason and present place
Printed the new one', '2026-10-03'),
('E-way bill', 'SIM-010-5', 'need more days in eway bill', 'need more days in eway invoice', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-22'),
('Job card', 'SIM-011-1', 'job card not closing labour open', 'job card not closing labour open', 'Resolved', 'Completed the open labour line and closed the job card.', 'Opened the job card
Checked the labour lines
Found one line in progress
Completed it
Closed the job card', '2026-11-10'),
('Job card', 'SIM-011-2', 'job card close error labour line pending', 'job card close error labour line pending', 'Closed', 'Completed the open labour line and closed the job card.', 'Opened the job card
Checked the labour lines
Found one line in progress
Completed it
Closed the job card', '2026-09-02'),
('Job card', 'SIM-011-3', 'unable to close job card work is completed', 'unable to close job card work is completed', 'Resolved', 'Completed the open labour line and closed the job card.', 'Opened the job card
Checked the labour lines
Found one line in progress
Completed it
Closed the job card', '2026-09-21'),
('Job card', 'SIM-011-4', 'jobcard says one labour is still in progress', 'job card says one labour is still in progress', 'Closed', 'Completed the open labour line and closed the job card.', 'Opened the job card
Checked the labour lines
Found one line in progress
Completed it
Closed the job card', '2026-10-10'),
('Job card', 'SIM-011-5', 'job card closing blocked by open operation', 'job card closing blocked by open operation', 'Resolved', 'Completed the open labour line and closed the job card.', 'Opened the job card
Checked the labour lines
Found one line in progress
Completed it
Closed the job card', '2026-10-29'),
('Job card', 'SIM-012-1', 'job card not closing part issued but not used', 'job card not closing part issued but not used', 'Resolved', 'Returned the part that was issued but not used and closed the job card.', 'Opened the job card
Checked the parts lines
Found a part that was issued and not used
Returned it to the store
Closed the job card', '2026-11-17'),
('Job card', 'SIM-012-2', 'extra part in job card cannot close', 'extra part in job card cannot close', 'Closed', 'Returned the part that was issued but not used and closed the job card.', 'Opened the job card
Checked the parts lines
Found a part that was issued and not used
Returned it to the store
Closed the job card', '2026-09-09'),
('Job card', 'SIM-012-3', 'job card pending due to unused part', 'job card pending due to unused part', 'Resolved', 'Returned the part that was issued but not used and closed the job card.', 'Opened the job card
Checked the parts lines
Found a part that was issued and not used
Returned it to the store
Closed the job card', '2026-09-28'),
('Job card', 'SIM-012-4', 'issued part not fitted still showing in job card', 'issued part not fitted still showing in job card', 'Closed', 'Returned the part that was issued but not used and closed the job card.', 'Opened the job card
Checked the parts lines
Found a part that was issued and not used
Returned it to the store
Closed the job card', '2026-10-17'),
('Job card', 'SIM-012-5', 'unable to close job card because of balance part', 'unable to close job card because of balance part', 'Resolved', 'Returned the part that was issued but not used and closed the job card.', 'Opened the job card
Checked the parts lines
Found a part that was issued and not used
Returned it to the store
Closed the job card', '2026-11-05'),
('Job card', 'SIM-013-1', 'closed job card need to reopen', 'closed job card need to reopen', 'Resolved', 'Asked an approver to open the closed job card again and added the work.', 'Opened the job card
Saw that it is closed
Asked an approver to reopen it
Added the missing work
Closed it again', '2026-11-24'),
('Job card', 'SIM-013-2', 'want to add labour after job card is closed', 'want to add labour after job card is closed', 'Closed', 'Asked an approver to open the closed job card again and added the work.', 'Opened the job card
Saw that it is closed
Asked an approver to reopen it
Added the missing work
Closed it again', '2026-09-16'),
('Job card', 'SIM-013-3', 'job card closed by mistake', 'job card closed by mistake', 'Resolved', 'Asked an approver to open the closed job card again and added the work.', 'Opened the job card
Saw that it is closed
Asked an approver to reopen it
Added the missing work
Closed it again', '2026-10-05'),
('Job card', 'SIM-013-4', 'how to open closed job card again', 'how to open closed job card again', 'Closed', 'Asked an approver to open the closed job card again and added the work.', 'Opened the job card
Saw that it is closed
Asked an approver to reopen it
Added the missing work
Closed it again', '2026-10-24'),
('Job card', 'SIM-013-5', 'need to edit job card after closing', 'need to edit job card after closing', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-12'),
('Job card', 'SIM-014-1', 'cannot open new job card vehicle already has open job card', 'cannot open new job card vehicle already has open job card', 'Resolved', 'Closed the older open job card of the same vehicle and opened a new one.', 'Searched the vehicle
Found an older open job card
Closed the old one
Opened the new job card', '2026-09-04'),
('Job card', 'SIM-014-2', 'duplicate job card not allowed for same vehicle', 'duplicate job card not allowed for same vehicle', 'Closed', 'Closed the older open job card of the same vehicle and opened a new one.', 'Searched the vehicle
Found an older open job card
Closed the old one
Opened the new job card', '2026-09-23'),
('Job card', 'SIM-014-3', 'job card already exists error', 'job card already exists error', 'Resolved', 'Closed the older open job card of the same vehicle and opened a new one.', 'Searched the vehicle
Found an older open job card
Closed the old one
Opened the new job card', '2026-10-12'),
('Job card', 'SIM-014-4', 'new jobcard not creating old one is pending', 'new job card not creating old one is pending', 'Closed', 'Closed the older open job card of the same vehicle and opened a new one.', 'Searched the vehicle
Found an older open job card
Closed the old one
Opened the new job card', '2026-10-31'),
('Job card', 'SIM-014-5', 'system says vehicle is already in workshop', 'system says vehicle is already in workshop', 'Resolved', 'Closed the older open job card of the same vehicle and opened a new one.', 'Searched the vehicle
Found an older open job card
Closed the old one
Opened the new job card', '2026-11-19'),
('Job card', 'SIM-015-1', 'labour not coming automatically in job card', 'labour not coming automatically in job card', 'Resolved', 'Selected the correct service type, so that the standard labour was added.', 'Opened the job card
Saw that the service type was general repair
Changed it to paid service
Saw that the standard labour was added', '2026-09-11'),
('Job card', 'SIM-015-2', 'standard labour missing in paid service', 'standard labour missing in paid service', 'Closed', 'Selected the correct service type, so that the standard labour was added.', 'Opened the job card
Saw that the service type was general repair
Changed it to paid service
Saw that the standard labour was added', '2026-09-30'),
('Job card', 'SIM-015-3', 'wrong service type selected in job card', 'wrong service type selected in job card', 'Resolved', 'Selected the correct service type, so that the standard labour was added.', 'Opened the job card
Saw that the service type was general repair
Changed it to paid service
Saw that the standard labour was added', '2026-10-19'),
('Job card', 'SIM-015-4', 'periodic service labour not added in jobcard', 'periodic service labour not added in job card', 'Closed', 'Selected the correct service type, so that the standard labour was added.', 'Opened the job card
Saw that the service type was general repair
Changed it to paid service
Saw that the standard labour was added', '2026-11-07'),
('Job card', 'SIM-015-5', 'job card shows no labour for 20000 km service', 'job card shows no labour for 20000 km service', 'Resolved', 'Selected the correct service type, so that the standard labour was added.', 'Opened the job card
Saw that the service type was general repair
Changed it to paid service
Saw that the standard labour was added', '2026-11-26'),
('Job card', 'SIM-016-1', 'job card print is cut from side', 'job card print is cut from side', 'Resolved', 'Printed the job card again after setting the printer to A4.', 'Opened the job card
Selected Print
Saw that the page size was wrong
Set it to A4
Printed again', '2026-09-18'),
('Job card', 'SIM-016-2', 'jobcard print half page coming', 'job card print half page coming', 'Closed', 'Printed the job card again after setting the printer to A4.', 'Opened the job card
Selected Print
Saw that the page size was wrong
Set it to A4
Printed again', '2026-10-07'),
('Job card', 'SIM-016-3', 'job card print alignment not proper', 'job card print alignment not proper', 'Resolved', 'Printed the job card again after setting the printer to A4.', 'Opened the job card
Selected Print
Saw that the page size was wrong
Set it to A4
Printed again', '2026-10-26'),
('Job card', 'SIM-016-4', 'job card printing on two pages', 'job card printing on two pages', 'Closed', 'Printed the job card again after setting the printer to A4.', 'Opened the job card
Selected Print
Saw that the page size was wrong
Set it to A4
Printed again', '2026-11-14'),
('Job card', 'SIM-016-5', 'customer copy of job card not printing full', 'customer copy of job card not printing full', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-06'),
('Job card', 'SIM-017-1', 'job card not saving promised time required', 'job card not saving promised time required', 'Resolved', 'Entered the promised delivery time, which is required before saving.', 'Opened the job card
Saw that the delivery time was empty
Entered the promised time
Saved the job card', '2026-09-25'),
('Job card', 'SIM-017-2', 'job card save error delivery date missing', 'job card save error delivery date missing', 'Closed', 'Entered the promised delivery time, which is required before saving.', 'Opened the job card
Saw that the delivery time was empty
Entered the promised time
Saved the job card', '2026-10-14'),
('Job card', 'SIM-017-3', 'mandatory field missing in job card', 'mandatory field missing in job card', 'Resolved', 'Entered the promised delivery time, which is required before saving.', 'Opened the job card
Saw that the delivery time was empty
Entered the promised time
Saved the job card', '2026-11-02'),
('Job card', 'SIM-017-4', 'expected delivery time blank job card not saved', 'expected delivery time blank job card not saved', 'Closed', 'Entered the promised delivery time, which is required before saving.', 'Opened the job card
Saw that the delivery time was empty
Entered the promised time
Saved the job card', '2026-11-21'),
('Job card', 'SIM-017-5', 'unable to save new job card', 'unable to save new job card', 'Resolved', 'Entered the promised delivery time, which is required before saving.', 'Opened the job card
Saw that the delivery time was empty
Entered the promised time
Saved the job card', '2026-09-13'),
('Vehicle check-in', 'SIM-018-1', 'km reading less than previous visit error', 'km reading less than previous visit error', 'Resolved', 'Checked the odometer and entered the reading, which must be higher than at the last visit.', 'Opened vehicle check-in
Saw that the reading is lower than the last one
Checked the odometer
Entered the correct reading
Saved', '2026-10-02'),
('Vehicle check-in', 'SIM-018-2', 'odometer reading not accepted', 'odometer reading not accepted', 'Closed', 'Checked the odometer and entered the reading, which must be higher than at the last visit.', 'Opened vehicle check-in
Saw that the reading is lower than the last one
Checked the odometer
Entered the correct reading
Saved', '2026-10-21'),
('Vehicle check-in', 'SIM-018-3', 'kilometer entry showing error in check in', 'kilometer entry showing error in check in', 'Resolved', 'Checked the odometer and entered the reading, which must be higher than at the last visit.', 'Opened vehicle check-in
Saw that the reading is lower than the last one
Checked the odometer
Entered the correct reading
Saved', '2026-11-09'),
('Vehicle check-in', 'SIM-018-4', 'current km lower than last service', 'current km lower than last service', 'Closed', 'Checked the odometer and entered the reading, which must be higher than at the last visit.', 'Opened vehicle check-in
Saw that the reading is lower than the last one
Checked the odometer
Entered the correct reading
Saved', '2026-09-01'),
('Vehicle check-in', 'SIM-018-5', 'meter changed so km not accepting', 'meter changed so km not accepting', 'Resolved', 'Checked the odometer and entered the reading, which must be higher than at the last visit.', 'Opened vehicle check-in
Saw that the reading is lower than the last one
Checked the odometer
Entered the correct reading
Saved', '2026-09-20'),
('Vehicle check-in', 'SIM-019-1', 'vehicle not found by registration number', 'vehicle not found by registration number', 'Resolved', 'Searched the vehicle by chassis number, because the registration number was new.', 'Opened vehicle check-in
Searched the registration number and found nothing
Searched the chassis number
Updated the registration number', '2026-10-09'),
('Vehicle check-in', 'SIM-019-2', 'car number not coming in check in search', 'car number not coming in check in search', 'Closed', 'Searched the vehicle by chassis number, because the registration number was new.', 'Opened vehicle check-in
Searched the registration number and found nothing
Searched the chassis number
Updated the registration number', '2026-10-28'),
('Vehicle check-in', 'SIM-019-3', 'new number plate vehicle not showing', 'new number plate vehicle not showing', 'Resolved', 'Searched the vehicle by chassis number, because the registration number was new.', 'Opened vehicle check-in
Searched the registration number and found nothing
Searched the chassis number
Updated the registration number', '2026-11-16'),
('Vehicle check-in', 'SIM-019-4', 'registration number changed vehicle not found', 'registration number changed vehicle not found', 'Closed', 'Searched the vehicle by chassis number, because the registration number was new.', 'Opened vehicle check-in
Searched the registration number and found nothing
Searched the chassis number
Updated the registration number', '2026-09-08'),
('Vehicle check-in', 'SIM-019-5', 'vehicle search gives no result', 'vehicle search gives no result', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-27'),
('Vehicle check-in', 'SIM-020-1', 'vehicle photo not uploading in check in', 'vehicle photo not uploading in check in', 'Resolved', 'Made the photos smaller and uploaded them again.', 'Opened vehicle photos
Saw that the file is too big
Changed the camera size in the tablet
Took the photos again
Uploaded them', '2026-10-16'),
('Vehicle check-in', 'SIM-020-2', 'car photos failing at reception', 'car photos failing at reception', 'Closed', 'Made the photos smaller and uploaded them again.', 'Opened vehicle photos
Saw that the file is too big
Changed the camera size in the tablet
Took the photos again
Uploaded them', '2026-11-04'),
('Vehicle check-in', 'SIM-020-3', 'image upload error size too large', 'image upload error size too large', 'Resolved', 'Made the photos smaller and uploaded them again.', 'Opened vehicle photos
Saw that the file is too big
Changed the camera size in the tablet
Took the photos again
Uploaded them', '2026-11-23'),
('Vehicle check-in', 'SIM-020-4', 'dent photos not getting attached', 'dent photos not getting attached', 'Closed', 'Made the photos smaller and uploaded them again.', 'Opened vehicle photos
Saw that the file is too big
Changed the camera size in the tablet
Took the photos again
Uploaded them', '2026-09-15'),
('Vehicle check-in', 'SIM-020-5', 'tablet photo upload stuck', 'tablet photo upload stuck', 'Resolved', 'Made the photos smaller and uploaded them again.', 'Opened vehicle photos
Saw that the file is too big
Changed the camera size in the tablet
Took the photos again
Uploaded them', '2026-10-04'),
('Vehicle check-in', 'SIM-021-1', 'check in not completing inventory list pending', 'check in not completing inventory list pending', 'Resolved', 'Entered the customer''s items in the inventory list, which is required before check-in.', 'Opened vehicle check-in
Saw that the inventory list was empty
Entered the items in the car
Took the signature
Saved', '2026-10-23'),
('Vehicle check-in', 'SIM-021-2', 'accessories list mandatory at check in', 'accessories list mandatory at check in', 'Closed', 'Entered the customer''s items in the inventory list, which is required before check-in.', 'Opened vehicle check-in
Saw that the inventory list was empty
Entered the items in the car
Took the signature
Saved', '2026-11-11'),
('Vehicle check-in', 'SIM-021-3', 'vehicle inventory not filled error', 'vehicle inventory not filled error', 'Resolved', 'Entered the customer''s items in the inventory list, which is required before check-in.', 'Opened vehicle check-in
Saw that the inventory list was empty
Entered the items in the car
Took the signature
Saved', '2026-09-03'),
('Vehicle check-in', 'SIM-021-4', 'customer belongings list not saving', 'customer belongings list not saving', 'Closed', 'Entered the customer''s items in the inventory list, which is required before check-in.', 'Opened vehicle check-in
Saw that the inventory list was empty
Entered the items in the car
Took the signature
Saved', '2026-09-22'),
('Vehicle check-in', 'SIM-021-5', 'signature required for vehicle inventory', 'signature required for vehicle inventory', 'Resolved', 'Entered the customer''s items in the inventory list, which is required before check-in.', 'Opened vehicle check-in
Saw that the inventory list was empty
Entered the items in the car
Took the signature
Saved', '2026-10-11'),
('Appointment', 'SIM-022-1', 'appointment not visible in calendar', 'appointment not visible in calendar', 'Resolved', 'Changed the calendar to the correct branch, where the appointment was visible.', 'Opened the appointment calendar
Saw that another branch was selected
Selected the correct branch
Found the appointment', '2026-10-30'),
('Appointment', 'SIM-022-2', 'booked appointment missing in list', 'booked appointment missing in list', 'Closed', 'Changed the calendar to the correct branch, where the appointment was visible.', 'Opened the appointment calendar
Saw that another branch was selected
Selected the correct branch
Found the appointment', '2026-11-18'),
('Appointment', 'SIM-022-3', 'customer has booking but calendar is empty', 'customer has booking but calendar is empty', 'Resolved', 'Changed the calendar to the correct branch, where the appointment was visible.', 'Opened the appointment calendar
Saw that another branch was selected
Selected the correct branch
Found the appointment', '2026-09-10'),
('Appointment', 'SIM-022-4', 'appointment made from app not showing at branch', 'appointment made from app not showing at branch', 'Closed', 'Changed the calendar to the correct branch, where the appointment was visible.', 'Opened the appointment calendar
Saw that another branch was selected
Selected the correct branch
Found the appointment', '2026-09-29'),
('Appointment', 'SIM-022-5', 'cannot see today appointments', 'cannot see today appointments', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-18'),
('Appointment', 'SIM-023-1', 'no slot available for appointment', 'no slot available for appointment', 'Resolved', 'Increased the number of bays for the day and booked the slot.', 'Opened the appointment calendar
Saw that the slot was full
Opened the capacity settings
Added a bay for the day
Booked the slot', '2026-11-06'),
('Appointment', 'SIM-023-2', 'appointment slot full but bay is empty', 'appointment slot full but bay is empty', 'Closed', 'Increased the number of bays for the day and booked the slot.', 'Opened the appointment calendar
Saw that the slot was full
Opened the capacity settings
Added a bay for the day
Booked the slot', '2026-11-25'),
('Appointment', 'SIM-023-3', 'unable to book appointment capacity over', 'unable to book appointment capacity over', 'Resolved', 'Increased the number of bays for the day and booked the slot.', 'Opened the appointment calendar
Saw that the slot was full
Opened the capacity settings
Added a bay for the day
Booked the slot', '2026-09-17'),
('Appointment', 'SIM-023-4', 'calendar shows fully booked', 'calendar shows fully booked', 'Closed', 'Increased the number of bays for the day and booked the slot.', 'Opened the appointment calendar
Saw that the slot was full
Opened the capacity settings
Added a bay for the day
Booked the slot', '2026-10-06'),
('Appointment', 'SIM-023-5', 'slot not opening for saturday', 'slot not opening for saturday', 'Resolved', 'Increased the number of bays for the day and booked the slot.', 'Opened the appointment calendar
Saw that the slot was full
Opened the capacity settings
Added a bay for the day
Booked the slot', '2026-10-25'),
('Appointment', 'SIM-024-1', 'how to change appointment date', 'how to change appointment date', 'Resolved', 'Moved the appointment to the new date instead of making a second one.', 'Opened the appointment
Selected Reschedule
Chose the new date
Saved it
Sent the message to the customer', '2026-11-13'),
('Appointment', 'SIM-024-2', 'appointment reschedule not saving', 'appointment reschedule not saving', 'Closed', 'Moved the appointment to the new date instead of making a second one.', 'Opened the appointment
Selected Reschedule
Chose the new date
Saved it
Sent the message to the customer', '2026-09-05'),
('Appointment', 'SIM-024-3', 'customer wants another day for service booking', 'customer wants another day for service booking', 'Resolved', 'Moved the appointment to the new date instead of making a second one.', 'Opened the appointment
Selected Reschedule
Chose the new date
Saved it
Sent the message to the customer', '2026-09-24'),
('Appointment', 'SIM-024-4', 'two appointments for same car after date change', 'two appointments for same car after date change', 'Closed', 'Moved the appointment to the new date instead of making a second one.', 'Opened the appointment
Selected Reschedule
Chose the new date
Saved it
Sent the message to the customer', '2026-10-13'),
('Appointment', 'SIM-024-5', 'postpone appointment option not working', 'postpone appointment option not working', 'Resolved', 'Moved the appointment to the new date instead of making a second one.', 'Opened the appointment
Selected Reschedule
Chose the new date
Saved it
Sent the message to the customer', '2026-11-01'),
('Appointment', 'SIM-025-1', 'customer did not come how to close appointment', 'customer did not come how to close appointment', 'Resolved', 'Entered the reason and marked the appointment as not arrived.', 'Opened the appointment
Selected Not arrived
Entered the reason
Saved, so that the slot became free', '2026-11-20'),
('Appointment', 'SIM-025-2', 'old appointment still open', 'old appointment still open', 'Closed', 'Entered the reason and marked the appointment as not arrived.', 'Opened the appointment
Selected Not arrived
Entered the reason
Saved, so that the slot became free', '2026-09-12'),
('Appointment', 'SIM-025-3', 'no show appointment not getting closed', 'no show appointment not getting closed', 'Resolved', 'Entered the reason and marked the appointment as not arrived.', 'Opened the appointment
Selected Not arrived
Entered the reason
Saved, so that the slot became free', '2026-10-01'),
('Appointment', 'SIM-025-4', 'appointment pending from last week', 'appointment pending from last week', 'Closed', 'Entered the reason and marked the appointment as not arrived.', 'Opened the appointment
Selected Not arrived
Entered the reason
Saved, so that the slot became free', '2026-10-20'),
('Appointment', 'SIM-025-5', 'cannot cancel appointment of yesterday', 'cannot cancel appointment of yesterday', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-08'),
('Technician work', 'SIM-026-1', 'technician name not showing in allocation', 'technician name not showing in allocation', 'Resolved', 'Added the technician to the shift of the day, so that the name was in the list.', 'Opened work allocation
Saw that the technician was missing
Opened the shift plan
Added the technician
Allocated the work', '2026-11-27'),
('Technician work', 'SIM-026-2', 'mechanic not coming in work list', 'mechanic not coming in work list', 'Closed', 'Added the technician to the shift of the day, so that the name was in the list.', 'Opened work allocation
Saw that the technician was missing
Opened the shift plan
Added the technician
Allocated the work', '2026-09-19'),
('Technician work', 'SIM-026-3', 'cannot assign job to technician', 'cannot assign job to technician', 'Resolved', 'Added the technician to the shift of the day, so that the name was in the list.', 'Opened work allocation
Saw that the technician was missing
Opened the shift plan
Added the technician
Allocated the work', '2026-10-08'),
('Technician work', 'SIM-026-4', 'technician missing in dropdown', 'technician missing in dropdown', 'Closed', 'Added the technician to the shift of the day, so that the name was in the list.', 'Opened work allocation
Saw that the technician was missing
Opened the shift plan
Added the technician
Allocated the work', '2026-10-27'),
('Technician work', 'SIM-026-5', 'new mechanic name not available for allocation', 'new mechanic name not available for allocation', 'Resolved', 'Added the technician to the shift of the day, so that the name was in the list.', 'Opened work allocation
Saw that the technician was missing
Opened the shift plan
Added the technician
Allocated the work', '2026-11-15'),
('Technician work', 'SIM-027-1', 'technician cannot start job clock already running', 'technician cannot start job clock already running', 'Resolved', 'Stopped the time booking that was still running on the last job.', 'Opened time booking
Found a booking still running on another job
Stopped it with the correct time
Started the new job', '2026-09-07'),
('Technician work', 'SIM-027-2', 'time booking not stopping', 'time booking not stopping', 'Closed', 'Stopped the time booking that was still running on the last job.', 'Opened time booking
Found a booking still running on another job
Stopped it with the correct time
Started the new job', '2026-09-26'),
('Technician work', 'SIM-027-3', 'mechanic clocked on two jobs', 'mechanic clocked on two jobs', 'Resolved', 'Stopped the time booking that was still running on the last job.', 'Opened time booking
Found a booking still running on another job
Stopped it with the correct time
Started the new job', '2026-10-15'),
('Technician work', 'SIM-027-4', 'work start button disabled technician busy', 'work start button disabled technician busy', 'Closed', 'Stopped the time booking that was still running on the last job.', 'Opened time booking
Found a booking still running on another job
Stopped it with the correct time
Started the new job', '2026-11-03'),
('Technician work', 'SIM-027-5', 'previous job time still running', 'previous job time still running', 'Resolved', 'Stopped the time booking that was still running on the last job.', 'Opened time booking
Found a booking still running on another job
Stopped it with the correct time
Started the new job', '2026-11-22'),
('Technician work', 'SIM-028-1', 'wrong time booked for technician', 'wrong time booked for technician', 'Resolved', 'An approver corrected the wrong times of the technician.', 'Opened time booking
Found the wrong end time
Asked an approver
Corrected the time with a reason
Saved', '2026-09-14'),
('Technician work', 'SIM-028-2', 'technician hours showing 14 hours for one job', 'technician hours showing 14 hours for one job', 'Closed', 'An approver corrected the wrong times of the technician.', 'Opened time booking
Found the wrong end time
Asked an approver
Corrected the time with a reason
Saved', '2026-10-03'),
('Technician work', 'SIM-028-3', 'need to correct clock out time', 'need to correct clock out time', 'Resolved', 'An approver corrected the wrong times of the technician.', 'Opened time booking
Found the wrong end time
Asked an approver
Corrected the time with a reason
Saved', '2026-10-22'),
('Technician work', 'SIM-028-4', 'mechanic forgot to stop time', 'mechanic forgot to stop time', 'Closed', 'An approver corrected the wrong times of the technician.', 'Opened time booking
Found the wrong end time
Asked an approver
Corrected the time with a reason
Saved', '2026-11-10'),
('Technician work', 'SIM-028-5', 'efficiency wrong due to wrong time booking', 'efficiency wrong due to wrong time booking', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-02'),
('Parts issue', 'SIM-029-1', 'part not issuing to job card stock in other location', 'part not issuing to job card stock in other location', 'Resolved', 'Changed the store location to the one where the part was in stock and issued it.', 'Opened parts issue
Saw stock zero in the main store
Checked the other locations
Selected the correct location
Issued the part', '2026-09-21'),
('Parts issue', 'SIM-029-2', 'parts issue error insufficient stock', 'parts issue error insufficient stock', 'Closed', 'Changed the store location to the one where the part was in stock and issued it.', 'Opened parts issue
Saw stock zero in the main store
Checked the other locations
Selected the correct location
Issued the part', '2026-10-10'),
('Parts issue', 'SIM-029-3', 'cannot issue part but it is in rack', 'cannot issue part but it is in rack', 'Resolved', 'Changed the store location to the one where the part was in stock and issued it.', 'Opened parts issue
Saw stock zero in the main store
Checked the other locations
Selected the correct location
Issued the part', '2026-10-29'),
('Parts issue', 'SIM-029-4', 'part available but system not issuing', 'part available but system not issuing', 'Closed', 'Changed the store location to the one where the part was in stock and issued it.', 'Opened parts issue
Saw stock zero in the main store
Checked the other locations
Selected the correct location
Issued the part', '2026-11-17'),
('Parts issue', 'SIM-029-5', 'wrong store location in parts issue', 'wrong store location in parts issue', 'Resolved', 'Changed the store location to the one where the part was in stock and issued it.', 'Opened parts issue
Saw stock zero in the main store
Checked the other locations
Selected the correct location
Issued the part', '2026-09-09'),
('Parts issue', 'SIM-030-1', 'parts request not reaching store', 'parts request not reaching store', 'Resolved', 'Approved the parts request in the store screen, then issued the part.', 'Opened the parts requests
Found the request waiting
Approved it
Issued the part to the job card', '2026-09-28'),
('Parts issue', 'SIM-030-2', 'requisition pending for approval', 'requisition pending for approval', 'Closed', 'Approved the parts request in the store screen, then issued the part.', 'Opened the parts requests
Found the request waiting
Approved it
Issued the part to the job card', '2026-10-17'),
('Parts issue', 'SIM-030-3', 'part request raised but store cannot see', 'part request raised but store cannot see', 'Resolved', 'Approved the parts request in the store screen, then issued the part.', 'Opened the parts requests
Found the request waiting
Approved it
Issued the part to the job card', '2026-11-05'),
('Parts issue', 'SIM-030-4', 'parts requisition stuck', 'parts requisition stuck', 'Closed', 'Approved the parts request in the store screen, then issued the part.', 'Opened the parts requests
Found the request waiting
Approved it
Issued the part to the job card', '2026-11-24'),
('Parts issue', 'SIM-030-5', 'advisor requested part not coming in issue list', 'advisor requested part not coming in issue list', 'Resolved', 'Approved the parts request in the store screen, then issued the part.', 'Opened the parts requests
Found the request waiting
Approved it
Issued the part to the job card', '2026-09-16'),
('Parts issue', 'SIM-031-1', 'old part number replaced by new number not issuing', 'old part number replaced by new number not issuing', 'Resolved', 'Issued the new part number that replaces the old one.', 'Opened parts issue
Saw that the old part number was replaced
Opened the replacement chain
Selected the new number
Issued it', '2026-10-05'),
('Parts issue', 'SIM-031-2', 'superseded part number error', 'superseded part number error', 'Closed', 'Issued the new part number that replaces the old one.', 'Opened parts issue
Saw that the old part number was replaced
Opened the replacement chain
Selected the new number
Issued it', '2026-10-24'),
('Parts issue', 'SIM-031-3', 'part number not valid any more', 'part number not valid any more', 'Resolved', 'Issued the new part number that replaces the old one.', 'Opened parts issue
Saw that the old part number was replaced
Opened the replacement chain
Selected the new number
Issued it', '2026-11-12'),
('Parts issue', 'SIM-031-4', 'alternate part not coming in system', 'alternate part not coming in system', 'Closed', 'Issued the new part number that replaces the old one.', 'Opened parts issue
Saw that the old part number was replaced
Opened the replacement chain
Selected the new number
Issued it', '2026-09-04'),
('Parts issue', 'SIM-031-5', 'part number changed by company', 'part number changed by company', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-23'),
('Parts issue', 'SIM-032-1', 'wrong part issued to job card', 'wrong part issued to job card', 'Resolved', 'Returned the wrong part from the job card and issued the correct one.', 'Opened parts return
Selected the job card
Returned the wrong part
Issued the correct part', '2026-10-12'),
('Parts issue', 'SIM-032-2', 'how to return part from job card', 'how to return part from job card', 'Closed', 'Returned the wrong part from the job card and issued the correct one.', 'Opened parts return
Selected the job card
Returned the wrong part
Issued the correct part', '2026-10-31'),
('Parts issue', 'SIM-032-3', 'part issued by mistake to other job', 'part issued by mistake to other job', 'Resolved', 'Returned the wrong part from the job card and issued the correct one.', 'Opened parts return
Selected the job card
Returned the wrong part
Issued the correct part', '2026-11-19'),
('Parts issue', 'SIM-032-4', 'need to remove part from jobcard', 'need to remove part from job card', 'Closed', 'Returned the wrong part from the job card and issued the correct one.', 'Opened parts return
Selected the job card
Returned the wrong part
Issued the correct part', '2026-09-11'),
('Parts issue', 'SIM-032-5', 'parts return from workshop not saving', 'parts return from workshop not saving', 'Resolved', 'Returned the wrong part from the job card and issued the correct one.', 'Opened parts return
Selected the job card
Returned the wrong part
Issued the correct part', '2026-09-30'),
('Parts / stock', 'SIM-033-1', 'stock not increased after receiving parts', 'stock not increased after receiving parts', 'Resolved', 'Posted the pending goods receipt, so that the stock increased.', 'Opened goods receipts
Found the receipt in draft
Checked the quantity
Posted it
Checked the stock again', '2026-10-19'),
('Parts / stock', 'SIM-033-2', 'part received but stock showing zero', 'part received but stock showing zero', 'Closed', 'Posted the pending goods receipt, so that the stock increased.', 'Opened goods receipts
Found the receipt in draft
Checked the quantity
Posted it
Checked the stock again', '2026-11-07'),
('Parts / stock', 'SIM-033-3', 'goods receipt pending so stock not updated', 'goods receipt pending so stock not updated', 'Resolved', 'Posted the pending goods receipt, so that the stock increased.', 'Opened goods receipts
Found the receipt in draft
Checked the quantity
Posted it
Checked the stock again', '2026-11-26'),
('Parts / stock', 'SIM-033-4', 'grn done but quantity not showing', 'grn done but quantity not showing', 'Closed', 'Posted the pending goods receipt, so that the stock increased.', 'Opened goods receipts
Found the receipt in draft
Checked the quantity
Posted it
Checked the stock again', '2026-09-18'),
('Parts / stock', 'SIM-033-5', 'parts came from supplier still zero in system', 'parts came from supplier still zero in system', 'Resolved', 'Posted the pending goods receipt, so that the stock increased.', 'Opened goods receipts
Found the receipt in draft
Checked the quantity
Posted it
Checked the stock again', '2026-10-07'),
('Parts / stock', 'SIM-034-1', 'stock is there but showing reserved', 'stock is there but showing reserved', 'Resolved', 'Released the reservation of an old job card, so that the part was free again.', 'Opened stock enquiry
Saw that the quantity was reserved
Opened the old job card
Released the reservation
Checked the free stock', '2026-10-26'),
('Parts / stock', 'SIM-034-2', 'part blocked for other job card', 'part blocked for other job card', 'Closed', 'Released the reservation of an old job card, so that the part was free again.', 'Opened stock enquiry
Saw that the quantity was reserved
Opened the old job card
Released the reservation
Checked the free stock', '2026-11-14'),
('Parts / stock', 'SIM-034-3', 'free stock zero but total stock available', 'free stock zero but total stock available', 'Resolved', 'Released the reservation of an old job card, so that the part was free again.', 'Opened stock enquiry
Saw that the quantity was reserved
Opened the old job card
Released the reservation
Checked the free stock', '2026-09-06'),
('Parts / stock', 'SIM-034-4', 'reserved quantity not releasing', 'reserved quantity not releasing', 'Closed', 'Released the reservation of an old job card, so that the part was free again.', 'Opened stock enquiry
Saw that the quantity was reserved
Opened the old job card
Released the reservation
Checked the free stock', '2026-09-25'),
('Parts / stock', 'SIM-034-5', 'part reserved for cancelled job', 'part reserved for cancelled job', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-14'),
('Parts / stock', 'SIM-035-1', 'stock enquiry showing other branch quantity', 'stock enquiry showing other branch quantity', 'Resolved', 'Selected the correct branch in the stock enquiry.', 'Opened stock enquiry
Saw that another branch was selected
Selected the own branch
Saw the correct quantity', '2026-11-02'),
('Parts / stock', 'SIM-035-2', 'wrong stock because branch is wrong', 'wrong stock because branch is wrong', 'Closed', 'Selected the correct branch in the stock enquiry.', 'Opened stock enquiry
Saw that another branch was selected
Selected the own branch
Saw the correct quantity', '2026-11-21'),
('Parts / stock', 'SIM-035-3', 'part stock different on two computers', 'part stock different on two computers', 'Resolved', 'Selected the correct branch in the stock enquiry.', 'Opened stock enquiry
Saw that another branch was selected
Selected the own branch
Saw the correct quantity', '2026-09-13'),
('Parts / stock', 'SIM-035-4', 'stock showing zero wrong branch selected', 'stock showing zero wrong branch selected', 'Closed', 'Selected the correct branch in the stock enquiry.', 'Opened stock enquiry
Saw that another branch was selected
Selected the own branch
Saw the correct quantity', '2026-10-02'),
('Parts / stock', 'SIM-035-5', 'quantity of head office coming instead of ours', 'quantity of head office coming instead of ours', 'Resolved', 'Selected the correct branch in the stock enquiry.', 'Opened stock enquiry
Saw that another branch was selected
Selected the own branch
Saw the correct quantity', '2026-10-21'),
('Parts / stock', 'SIM-036-1', 'old price coming for part', 'old price coming for part', 'Resolved', 'Updated the price list, so that the new price was used.', 'Opened the item master
Saw the old price
Imported the new price list
Opened the bill again
Checked the price', '2026-11-09'),
('Parts / stock', 'SIM-036-2', 'mrp not updated in system', 'mrp not updated in system', 'Closed', 'Updated the price list, so that the new price was used.', 'Opened the item master
Saw the old price
Imported the new price list
Opened the bill again
Checked the price', '2026-09-01'),
('Parts / stock', 'SIM-036-3', 'part price different from price list', 'part price different from price list', 'Resolved', 'Updated the price list, so that the new price was used.', 'Opened the item master
Saw the old price
Imported the new price list
Opened the bill again
Checked the price', '2026-09-20'),
('Parts / stock', 'SIM-036-4', 'new price list not reflecting', 'new price list not reflecting', 'Closed', 'Updated the price list, so that the new price was used.', 'Opened the item master
Saw the old price
Imported the new price list
Opened the bill again
Checked the price', '2026-10-09'),
('Parts / stock', 'SIM-036-5', 'part rate showing wrong', 'part rate showing wrong', 'Resolved', 'Updated the price list, so that the new price was used.', 'Opened the item master
Saw the old price
Imported the new price list
Opened the bill again
Checked the price', '2026-10-28'),
('Parts / stock', 'SIM-037-1', 'part number not found in system', 'part number not found in system', 'Resolved', 'Created the part in the item master with HSN code and tax rate.', 'Searched the part number and found nothing
Opened the item master
Entered name, HSN code and tax rate
Saved the part', '2026-11-16'),
('Parts / stock', 'SIM-037-2', 'new part not in item master', 'new part not in item master', 'Closed', 'Created the part in the item master with HSN code and tax rate.', 'Searched the part number and found nothing
Opened the item master
Entered name, HSN code and tax rate
Saved the part', '2026-09-08'),
('Parts / stock', 'SIM-037-3', 'part code does not exist error', 'part code does not exist error', 'Resolved', 'Created the part in the item master with HSN code and tax rate.', 'Searched the part number and found nothing
Opened the item master
Entered name, HSN code and tax rate
Saved the part', '2026-09-27'),
('Parts / stock', 'SIM-037-4', 'how to add new spare part', 'how to add new spare part', 'Closed', 'Created the part in the item master with HSN code and tax rate.', 'Searched the part number and found nothing
Opened the item master
Entered name, HSN code and tax rate
Saved the part', '2026-10-16'),
('Parts / stock', 'SIM-037-5', 'accessory item not available in list', 'accessory item not available in list', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-04'),
('Parts order', 'SIM-038-1', 'parts order not going to supplier', 'parts order not going to supplier', 'Resolved', 'Sent the order again after the connection to the supplier was back.', 'Opened the parts order
Saw the status not sent
Checked the supplier connection
Sent the order again
Saw the order number', '2026-11-23'),
('Parts order', 'SIM-038-2', 'order status not sent', 'order status not sent', 'Closed', 'Sent the order again after the connection to the supplier was back.', 'Opened the parts order
Saw the status not sent
Checked the supplier connection
Sent the order again
Saw the order number', '2026-09-15'),
('Parts order', 'SIM-038-3', 'purchase order stuck in draft', 'purchase order stuck in draft', 'Resolved', 'Sent the order again after the connection to the supplier was back.', 'Opened the parts order
Saw the status not sent
Checked the supplier connection
Sent the order again
Saw the order number', '2026-10-04'),
('Parts order', 'SIM-038-4', 'supplier did not receive our order', 'supplier did not receive our order', 'Closed', 'Sent the order again after the connection to the supplier was back.', 'Opened the parts order
Saw the status not sent
Checked the supplier connection
Sent the order again
Saw the order number', '2026-10-23'),
('Parts order', 'SIM-038-5', 'parts order submit error', 'parts order submit error', 'Resolved', 'Sent the order again after the connection to the supplier was back.', 'Opened the parts order
Saw the status not sent
Checked the supplier connection
Sent the order again
Saw the order number', '2026-11-11'),
('Parts order', 'SIM-039-1', 'back order part date not showing', 'back order part date not showing', 'Resolved', 'Refreshed the back order and told the customer the new date.', 'Opened the back order list
Selected the part
Refreshed the supplier status
Saw the new date
Told the customer', '2026-09-03'),
('Parts order', 'SIM-039-2', 'when will back order part come', 'when will back order part come', 'Closed', 'Refreshed the back order and told the customer the new date.', 'Opened the back order list
Selected the part
Refreshed the supplier status
Saw the new date
Told the customer', '2026-09-22'),
('Parts order', 'SIM-039-3', 'expected date of ordered part blank', 'expected date of ordered part blank', 'Resolved', 'Refreshed the back order and told the customer the new date.', 'Opened the back order list
Selected the part
Refreshed the supplier status
Saw the new date
Told the customer', '2026-10-11'),
('Parts order', 'SIM-039-4', 'part on back order from long time', 'part on back order from long time', 'Closed', 'Refreshed the back order and told the customer the new date.', 'Opened the back order list
Selected the part
Refreshed the supplier status
Saw the new date
Told the customer', '2026-10-30'),
('Parts order', 'SIM-039-5', 'supplier status not updated for pending part', 'supplier status not updated for pending part', 'Resolved', 'Refreshed the back order and told the customer the new date.', 'Opened the back order list
Selected the part
Refreshed the supplier status
Saw the new date
Told the customer', '2026-11-18'),
('Parts order', 'SIM-040-1', 'received less quantity than ordered', 'received less quantity than ordered', 'Resolved', 'Received the quantity that came and left the rest open.', 'Opened the goods receipt
Compared it with the supplier invoice
Entered the quantity that came
Left the rest open
Posted it', '2026-09-10'),
('Parts order', 'SIM-040-2', 'short supply from supplier', 'short supply from supplier', 'Closed', 'Received the quantity that came and left the rest open.', 'Opened the goods receipt
Compared it with the supplier invoice
Entered the quantity that came
Left the rest open
Posted it', '2026-09-29'),
('Parts order', 'SIM-040-3', 'supplier invoice shows 10 but got 8', 'supplier invoice shows 10 but got 8', 'Resolved', 'Received the quantity that came and left the rest open.', 'Opened the goods receipt
Compared it with the supplier invoice
Entered the quantity that came
Left the rest open
Posted it', '2026-10-18'),
('Parts order', 'SIM-040-4', 'partial receipt not possible', 'partial receipt not possible', 'Closed', 'Received the quantity that came and left the rest open.', 'Opened the goods receipt
Compared it with the supplier invoice
Entered the quantity that came
Left the rest open
Posted it', '2026-11-06'),
('Parts order', 'SIM-040-5', 'quantity mismatch in goods receipt', 'quantity mismatch in goods receipt', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-25'),
('Parts order', 'SIM-041-1', 'same part ordered two times', 'same part ordered two times', 'Resolved', 'Cancelled the double order before the supplier confirmed it.', 'Opened the parts orders
Found two orders for the same part
Checked that the second was not confirmed
Cancelled it', '2026-09-17'),
('Parts order', 'SIM-041-2', 'duplicate parts order', 'duplicate parts order', 'Closed', 'Cancelled the double order before the supplier confirmed it.', 'Opened the parts orders
Found two orders for the same part
Checked that the second was not confirmed
Cancelled it', '2026-10-06'),
('Parts order', 'SIM-041-3', 'cancel purchase order not working', 'cancel purchase order not working', 'Resolved', 'Cancelled the double order before the supplier confirmed it.', 'Opened the parts orders
Found two orders for the same part
Checked that the second was not confirmed
Cancelled it', '2026-10-25'),
('Parts order', 'SIM-041-4', 'wrong part ordered need to cancel', 'wrong part ordered need to cancel', 'Closed', 'Cancelled the double order before the supplier confirmed it.', 'Opened the parts orders
Found two orders for the same part
Checked that the second was not confirmed
Cancelled it', '2026-11-13'),
('Parts order', 'SIM-041-5', 'order cancel option not coming', 'order cancel option not coming', 'Resolved', 'Cancelled the double order before the supplier confirmed it.', 'Opened the parts orders
Found two orders for the same part
Checked that the second was not confirmed
Cancelled it', '2026-09-05'),
('Stock transfer', 'SIM-042-1', 'stock transfer not received at branch', 'stock transfer not received at branch', 'Resolved', 'Posted the transfer at the sending branch.', 'Opened the transfer list
Found the transfer in draft at the sending branch
Posted it there
Saw it at the receiving branch', '2026-09-24'),
('Stock transfer', 'SIM-042-2', 'transfer from other branch not visible', 'transfer from other branch not visible', 'Closed', 'Posted the transfer at the sending branch.', 'Opened the transfer list
Found the transfer in draft at the sending branch
Posted it there
Saw it at the receiving branch', '2026-10-13'),
('Stock transfer', 'SIM-042-3', 'branch transfer not showing for receiving', 'branch transfer not showing for receiving', 'Resolved', 'Posted the transfer at the sending branch.', 'Opened the transfer list
Found the transfer in draft at the sending branch
Posted it there
Saw it at the receiving branch', '2026-11-01'),
('Stock transfer', 'SIM-042-4', 'sent part to branch but they cannot see', 'sent part to branch but they cannot see', 'Closed', 'Posted the transfer at the sending branch.', 'Opened the transfer list
Found the transfer in draft at the sending branch
Posted it there
Saw it at the receiving branch', '2026-11-20'),
('Stock transfer', 'SIM-042-5', 'transfer document in draft', 'transfer document in draft', 'Resolved', 'Posted the transfer at the sending branch.', 'Opened the transfer list
Found the transfer in draft at the sending branch
Posted it there
Saw it at the receiving branch', '2026-09-12'),
('Stock transfer', 'SIM-043-1', 'stock transfer in transit since many days', 'stock transfer in transit since many days', 'Resolved', 'Received the transfer at the receiving branch, so that the status changed.', 'Opened the transfer list
Found the transfer in transit
Checked the parts
Selected Receive
Saw the stock increase', '2026-10-01'),
('Stock transfer', 'SIM-043-2', 'transfer part arrived but status in transit', 'transfer part arrived but status in transit', 'Closed', 'Received the transfer at the receiving branch, so that the status changed.', 'Opened the transfer list
Found the transfer in transit
Checked the parts
Selected Receive
Saw the stock increase', '2026-10-20'),
('Stock transfer', 'SIM-043-3', 'how to receive transfer', 'how to receive transfer', 'Resolved', 'Received the transfer at the receiving branch, so that the status changed.', 'Opened the transfer list
Found the transfer in transit
Checked the parts
Selected Receive
Saw the stock increase', '2026-11-08'),
('Stock transfer', 'SIM-043-4', 'in transit quantity not coming in stock', 'in transit quantity not coming in stock', 'Closed', 'Received the transfer at the receiving branch, so that the status changed.', 'Opened the transfer list
Found the transfer in transit
Checked the parts
Selected Receive
Saw the stock increase', '2026-11-27'),
('Stock transfer', 'SIM-043-5', 'transfer receive button not pressed', 'transfer receive button not pressed', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-19'),
('Stock transfer', 'SIM-044-1', 'damaged part received in transfer', 'damaged part received in transfer', 'Resolved', 'Rejected the damaged part with a reason, so that it went back to the sending branch.', 'Opened the transfer
Found one part damaged
Entered the rejected quantity and the reason
Received the rest', '2026-10-08'),
('Stock transfer', 'SIM-044-2', 'how to reject part in stock transfer', 'how to reject part in stock transfer', 'Closed', 'Rejected the damaged part with a reason, so that it went back to the sending branch.', 'Opened the transfer
Found one part damaged
Entered the rejected quantity and the reason
Received the rest', '2026-10-27'),
('Stock transfer', 'SIM-044-3', 'transfer came with broken item', 'transfer came with broken item', 'Resolved', 'Rejected the damaged part with a reason, so that it went back to the sending branch.', 'Opened the transfer
Found one part damaged
Entered the rejected quantity and the reason
Received the rest', '2026-11-15'),
('Stock transfer', 'SIM-044-4', 'wrong part came from other branch', 'wrong part came from other branch', 'Closed', 'Rejected the damaged part with a reason, so that it went back to the sending branch.', 'Opened the transfer
Found one part damaged
Entered the rejected quantity and the reason
Received the rest', '2026-09-07'),
('Stock transfer', 'SIM-044-5', 'transfer return to sending branch', 'transfer return to sending branch', 'Resolved', 'Rejected the damaged part with a reason, so that it went back to the sending branch.', 'Opened the transfer
Found one part damaged
Entered the rejected quantity and the reason
Received the rest', '2026-09-26'),
('Payment / receipt', 'SIM-045-1', 'receipt not printing', 'receipt not printing', 'Resolved', 'Selected the correct printer and printed the receipt again.', 'Opened the receipt list
Selected Reprint
Saw that another printer was selected
Selected the correct one
Printed', '2026-10-15'),
('Payment / receipt', 'SIM-045-2', 'payment slip print not coming', 'payment slip print not coming', 'Closed', 'Selected the correct printer and printed the receipt again.', 'Opened the receipt list
Selected Reprint
Saw that another printer was selected
Selected the correct one
Printed', '2026-11-03'),
('Payment / receipt', 'SIM-045-3', 'receipt going to other printer', 'receipt going to other printer', 'Resolved', 'Selected the correct printer and printed the receipt again.', 'Opened the receipt list
Selected Reprint
Saw that another printer was selected
Selected the correct one
Printed', '2026-11-22'),
('Payment / receipt', 'SIM-045-4', 'cash counter printer not giving receipt', 'cash counter printer not giving receipt', 'Closed', 'Selected the correct printer and printed the receipt again.', 'Opened the receipt list
Selected Reprint
Saw that another printer was selected
Selected the correct one
Printed', '2026-09-14'),
('Payment / receipt', 'SIM-045-5', 'receipt print command given but no paper', 'receipt print command given but no paper', 'Resolved', 'Selected the correct printer and printed the receipt again.', 'Opened the receipt list
Selected Reprint
Saw that another printer was selected
Selected the correct one
Printed', '2026-10-03'),
('Payment / receipt', 'SIM-046-1', 'two receipts made for one payment', 'two receipts made for one payment', 'Resolved', 'Found the first receipt and cancelled the second one.', 'Opened the receipt list
Found two receipts for one payment
Checked the bank message
Cancelled the second receipt', '2026-10-22'),
('Payment / receipt', 'SIM-046-2', 'payment entered double', 'payment entered double', 'Closed', 'Found the first receipt and cancelled the second one.', 'Opened the receipt list
Found two receipts for one payment
Checked the bank message
Cancelled the second receipt', '2026-11-10'),
('Payment / receipt', 'SIM-046-3', 'duplicate receipt for same invoice', 'duplicate receipt for same invoice', 'Resolved', 'Found the first receipt and cancelled the second one.', 'Opened the receipt list
Found two receipts for one payment
Checked the bank message
Cancelled the second receipt', '2026-09-02'),
('Payment / receipt', 'SIM-046-4', 'customer amount deducted twice in system', 'customer amount deducted twice in system', 'Closed', 'Found the first receipt and cancelled the second one.', 'Opened the receipt list
Found two receipts for one payment
Checked the bank message
Cancelled the second receipt', '2026-09-21'),
('Payment / receipt', 'SIM-046-5', 'how to cancel extra receipt', 'how to cancel extra receipt', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-10'),
('Payment / receipt', 'SIM-047-1', 'card payment done but status pending', 'card payment done but status pending', 'Resolved', 'Checked the card machine slip and entered the payment by hand.', 'Opened the payment
Saw that the card payment was pending
Checked the slip of the card machine
Entered the reference number
Saved the receipt', '2026-10-29'),
('Payment / receipt', 'SIM-047-2', 'card machine amount not coming in system', 'card machine amount not coming in system', 'Closed', 'Checked the card machine slip and entered the payment by hand.', 'Opened the payment
Saw that the card payment was pending
Checked the slip of the card machine
Entered the reference number
Saved the receipt', '2026-11-17'),
('Payment / receipt', 'SIM-047-3', 'upi payment received but invoice unpaid', 'upi payment received but invoice unpaid', 'Resolved', 'Checked the card machine slip and entered the payment by hand.', 'Opened the payment
Saw that the card payment was pending
Checked the slip of the card machine
Entered the reference number
Saved the receipt', '2026-09-09'),
('Payment / receipt', 'SIM-047-4', 'online payment not updated in bill', 'online payment not updated in invoice', 'Closed', 'Checked the card machine slip and entered the payment by hand.', 'Opened the payment
Saw that the card payment was pending
Checked the slip of the card machine
Entered the reference number
Saved the receipt', '2026-09-28'),
('Payment / receipt', 'SIM-047-5', 'swipe successful but receipt not generated', 'swipe successful but receipt not generated', 'Resolved', 'Checked the card machine slip and entered the payment by hand.', 'Opened the payment
Saw that the card payment was pending
Checked the slip of the card machine
Entered the reference number
Saved the receipt', '2026-10-17'),
('Payment / receipt', 'SIM-048-1', 'cash selected instead of card in receipt', 'cash selected instead of card in receipt', 'Resolved', 'Changed the payment type of the receipt from cash to card.', 'Opened the receipt
Saw the wrong payment type
Asked an approver to release it
Changed cash to card
Saved', '2026-11-05'),
('Payment / receipt', 'SIM-048-2', 'wrong payment mode in receipt', 'wrong payment mode in receipt', 'Closed', 'Changed the payment type of the receipt from cash to card.', 'Opened the receipt
Saw the wrong payment type
Asked an approver to release it
Changed cash to card
Saved', '2026-11-24'),
('Payment / receipt', 'SIM-048-3', 'receipt mode need to change', 'receipt mode need to change', 'Resolved', 'Changed the payment type of the receipt from cash to card.', 'Opened the receipt
Saw the wrong payment type
Asked an approver to release it
Changed cash to card
Saved', '2026-09-16'),
('Payment / receipt', 'SIM-048-4', 'cheque payment entered as cash', 'cheque payment entered as cash', 'Closed', 'Changed the payment type of the receipt from cash to card.', 'Opened the receipt
Saw the wrong payment type
Asked an approver to release it
Changed cash to card
Saved', '2026-10-05'),
('Payment / receipt', 'SIM-048-5', 'how to correct payment type', 'how to correct payment type', 'Resolved', 'Changed the payment type of the receipt from cash to card.', 'Opened the receipt
Saw the wrong payment type
Asked an approver to release it
Changed cash to card
Saved', '2026-10-24'),
('Payment / receipt', 'SIM-049-1', 'payment adjusted in wrong invoice', 'payment adjusted in wrong invoice', 'Resolved', 'Allocated the payment to the correct invoice.', 'Opened the customer account
Found the payment on another invoice
Removed the allocation
Allocated it to the correct invoice', '2026-11-12'),
('Payment / receipt', 'SIM-049-2', 'receipt linked to other customer bill', 'receipt linked to other customer invoice', 'Closed', 'Allocated the payment to the correct invoice.', 'Opened the customer account
Found the payment on another invoice
Removed the allocation
Allocated it to the correct invoice', '2026-09-04'),
('Payment / receipt', 'SIM-049-3', 'invoice still showing due after payment', 'invoice still showing due after payment', 'Resolved', 'Allocated the payment to the correct invoice.', 'Opened the customer account
Found the payment on another invoice
Removed the allocation
Allocated it to the correct invoice', '2026-09-23'),
('Payment / receipt', 'SIM-049-4', 'payment not matching with invoice', 'payment not matching with invoice', 'Closed', 'Allocated the payment to the correct invoice.', 'Opened the customer account
Found the payment on another invoice
Removed the allocation
Allocated it to the correct invoice', '2026-10-12'),
('Payment / receipt', 'SIM-049-5', 'amount posted to wrong bill', 'amount posted to wrong invoice', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-31'),
('Advance and refund', 'SIM-050-1', 'advance not adjusted in invoice', 'advance not adjusted in invoice', 'Resolved', 'Selected the advance in the invoice, so that the amount was reduced.', 'Opened the invoice
Saw that the advance was not selected
Opened the advances of the customer
Selected the advance
Saved the invoice', '2026-11-19'),
('Advance and refund', 'SIM-050-2', 'advance amount not reducing from bill', 'advance amount not reducing from invoice', 'Closed', 'Selected the advance in the invoice, so that the amount was reduced.', 'Opened the invoice
Saw that the advance was not selected
Opened the advances of the customer
Selected the advance
Saved the invoice', '2026-09-11'),
('Advance and refund', 'SIM-050-3', 'customer advance not showing at billing', 'customer advance not showing at billing', 'Resolved', 'Selected the advance in the invoice, so that the amount was reduced.', 'Opened the invoice
Saw that the advance was not selected
Opened the advances of the customer
Selected the advance
Saved the invoice', '2026-09-30'),
('Advance and refund', 'SIM-050-4', 'deposit paid earlier not deducted', 'deposit paid earlier not deducted', 'Closed', 'Selected the advance in the invoice, so that the amount was reduced.', 'Opened the invoice
Saw that the advance was not selected
Opened the advances of the customer
Selected the advance
Saved the invoice', '2026-10-19'),
('Advance and refund', 'SIM-050-5', 'token amount not coming in final bill', 'token amount not coming in final invoice', 'Resolved', 'Selected the advance in the invoice, so that the amount was reduced.', 'Opened the invoice
Saw that the advance was not selected
Opened the advances of the customer
Selected the advance
Saved the invoice', '2026-11-07'),
('Advance and refund', 'SIM-051-1', 'refund not getting processed', 'refund not getting processed', 'Resolved', 'Asked an approver to release the refund and paid it to the customer.', 'Opened the refund
Saw that it waits for approval
Asked an approver to release it
Paid the amount
Printed the refund slip', '2026-11-26'),
('Advance and refund', 'SIM-051-2', 'refund pending for approval', 'refund pending for approval', 'Closed', 'Asked an approver to release the refund and paid it to the customer.', 'Opened the refund
Saw that it waits for approval
Asked an approver to release it
Paid the amount
Printed the refund slip', '2026-09-18'),
('Advance and refund', 'SIM-051-3', 'customer refund stuck', 'customer refund stuck', 'Resolved', 'Asked an approver to release the refund and paid it to the customer.', 'Opened the refund
Saw that it waits for approval
Asked an approver to release it
Paid the amount
Printed the refund slip', '2026-10-07'),
('Advance and refund', 'SIM-051-4', 'how to return advance to customer', 'how to return advance to customer', 'Closed', 'Asked an approver to release the refund and paid it to the customer.', 'Opened the refund
Saw that it waits for approval
Asked an approver to release it
Paid the amount
Printed the refund slip', '2026-10-26'),
('Advance and refund', 'SIM-051-5', 'cancelled service advance refund not done', 'cancelled service advance refund not done', 'Resolved', 'Asked an approver to release the refund and paid it to the customer.', 'Opened the refund
Saw that it waits for approval
Asked an approver to release it
Paid the amount
Printed the refund slip', '2026-11-14'),
('Credit note', 'SIM-052-1', 'invoice made on wrong customer name', 'invoice made on wrong customer name', 'Resolved', 'Made a credit note for the wrong invoice and a new invoice for the correct customer.', 'Opened the invoice
Selected Make credit note
Chose the reason wrong customer
Made a new invoice for the correct customer', '2026-09-06'),
('Credit note', 'SIM-052-2', 'bill generated for other party how to cancel', 'invoice generated for other party how to cancel', 'Closed', 'Made a credit note for the wrong invoice and a new invoice for the correct customer.', 'Opened the invoice
Selected Make credit note
Chose the reason wrong customer
Made a new invoice for the correct customer', '2026-09-25'),
('Credit note', 'SIM-052-3', 'need credit note for wrong bill', 'need credit note for wrong invoice', 'Resolved', 'Made a credit note for the wrong invoice and a new invoice for the correct customer.', 'Opened the invoice
Selected Make credit note
Chose the reason wrong customer
Made a new invoice for the correct customer', '2026-10-14'),
('Credit note', 'SIM-052-4', 'customer name wrong in final invoice', 'customer name wrong in final invoice', 'Closed', 'Made a credit note for the wrong invoice and a new invoice for the correct customer.', 'Opened the invoice
Selected Make credit note
Chose the reason wrong customer
Made a new invoice for the correct customer', '2026-11-02'),
('Credit note', 'SIM-052-5', 'invoice to be reversed wrong gst number', 'invoice to be reversed wrong gst number', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-21'),
('Credit note', 'SIM-053-1', 'credit note amount more than invoice error', 'credit note amount more than invoice error', 'Resolved', 'Reduced the amount of the credit note to the open amount of the invoice.', 'Opened the credit note
Saw that the amount is higher than the invoice
Entered the open amount
Saved it', '2026-09-13'),
('Credit note', 'SIM-053-2', 'credit note not saving amount exceeds', 'credit note not saving amount exceeds', 'Closed', 'Reduced the amount of the credit note to the open amount of the invoice.', 'Opened the credit note
Saw that the amount is higher than the invoice
Entered the open amount
Saved it', '2026-10-02'),
('Credit note', 'SIM-053-3', 'partial credit note not possible', 'partial credit note not possible', 'Resolved', 'Reduced the amount of the credit note to the open amount of the invoice.', 'Opened the credit note
Saw that the amount is higher than the invoice
Entered the open amount
Saved it', '2026-10-21'),
('Credit note', 'SIM-053-4', 'credit note error balance less', 'credit note error balance less', 'Closed', 'Reduced the amount of the credit note to the open amount of the invoice.', 'Opened the credit note
Saw that the amount is higher than the invoice
Entered the open amount
Saved it', '2026-11-09'),
('Credit note', 'SIM-053-5', 'cannot make credit note for full value', 'cannot make credit note for full value', 'Resolved', 'Reduced the amount of the credit note to the open amount of the invoice.', 'Opened the credit note
Saw that the amount is higher than the invoice
Entered the open amount
Saved it', '2026-09-01'),
('Discount', 'SIM-054-1', 'discount not allowed more than limit', 'discount not allowed more than limit', 'Resolved', 'Asked the manager to approve the discount, which was above the limit.', 'Opened the invoice
Saw that the discount is above the limit
Sent it to the manager
Saved the invoice after the approval', '2026-09-20'),
('Discount', 'SIM-054-2', 'discount approval pending', 'discount approval pending', 'Closed', 'Asked the manager to approve the discount, which was above the limit.', 'Opened the invoice
Saw that the discount is above the limit
Sent it to the manager
Saved the invoice after the approval', '2026-10-09'),
('Discount', 'SIM-054-3', 'cannot give 15 percent discount', 'cannot give 15 percent discount', 'Resolved', 'Asked the manager to approve the discount, which was above the limit.', 'Opened the invoice
Saw that the discount is above the limit
Sent it to the manager
Saved the invoice after the approval', '2026-10-28'),
('Discount', 'SIM-054-4', 'discount option disabled in invoice', 'discount option disabled in invoice', 'Closed', 'Asked the manager to approve the discount, which was above the limit.', 'Opened the invoice
Saw that the discount is above the limit
Sent it to the manager
Saved the invoice after the approval', '2026-11-16'),
('Discount', 'SIM-054-5', 'extra discount needs manager permission', 'extra discount needs manager permission', 'Resolved', 'Asked the manager to approve the discount, which was above the limit.', 'Opened the invoice
Saw that the discount is above the limit
Sent it to the manager
Saved the invoice after the approval', '2026-09-08'),
('Discount', 'SIM-055-1', 'coupon code not applying in bill', 'coupon code not applying in invoice', 'Resolved', 'Entered the coupon before the invoice was made final.', 'Opened the invoice
Saw that it was final
Cancelled the final step
Entered the coupon code
Made the invoice final again', '2026-09-27'),
('Discount', 'SIM-055-2', 'offer discount not coming in invoice', 'offer discount not coming in invoice', 'Closed', 'Entered the coupon before the invoice was made final.', 'Opened the invoice
Saw that it was final
Cancelled the final step
Entered the coupon code
Made the invoice final again', '2026-10-16'),
('Discount', 'SIM-055-3', 'promo code invalid message', 'promo code invalid message', 'Resolved', 'Entered the coupon before the invoice was made final.', 'Opened the invoice
Saw that it was final
Cancelled the final step
Entered the coupon code
Made the invoice final again', '2026-11-04'),
('Discount', 'SIM-055-4', 'campaign discount missing in bill', 'campaign discount missing in invoice', 'Closed', 'Entered the coupon before the invoice was made final.', 'Opened the invoice
Saw that it was final
Cancelled the final step
Entered the coupon code
Made the invoice final again', '2026-11-23'),
('Discount', 'SIM-055-5', 'festival offer not working in billing', 'festival offer not working in billing', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-15'),
('Discount', 'SIM-056-1', 'discount applied on parts instead of labour', 'discount applied on parts instead of labour', 'Resolved', 'Entered the discount on the labour line instead of the parts line.', 'Opened the invoice
Saw the discount on the parts line
Removed it
Entered it on the labour line
Saved', '2026-10-04'),
('Discount', 'SIM-056-2', 'labour discount not coming', 'labour discount not coming', 'Closed', 'Entered the discount on the labour line instead of the parts line.', 'Opened the invoice
Saw the discount on the parts line
Removed it
Entered it on the labour line
Saved', '2026-10-23'),
('Discount', 'SIM-056-3', 'discount showing on wrong line', 'discount showing on wrong line', 'Resolved', 'Entered the discount on the labour line instead of the parts line.', 'Opened the invoice
Saw the discount on the parts line
Removed it
Entered it on the labour line
Saved', '2026-11-11'),
('Discount', 'SIM-056-4', 'only labour discount required', 'only labour discount required', 'Closed', 'Entered the discount on the labour line instead of the parts line.', 'Opened the invoice
Saw the discount on the parts line
Removed it
Entered it on the labour line
Saved', '2026-09-03'),
('Discount', 'SIM-056-5', 'discount calculated on total not on labour', 'discount calculated on total not on labour', 'Resolved', 'Entered the discount on the labour line instead of the parts line.', 'Opened the invoice
Saw the discount on the parts line
Removed it
Entered it on the labour line
Saved', '2026-09-22'),
('Estimate', 'SIM-057-1', 'estimate not converting to job card', 'estimate not converting to job card', 'Resolved', 'Changed the estimate into a job card after the customer approved it.', 'Opened the estimate
Entered the approval of the customer
Selected Make job card
Checked the lines', '2026-10-11'),
('Estimate', 'SIM-057-2', 'how to make job card from estimate', 'how to make job card from estimate', 'Closed', 'Changed the estimate into a job card after the customer approved it.', 'Opened the estimate
Entered the approval of the customer
Selected Make job card
Checked the lines', '2026-10-30'),
('Estimate', 'SIM-057-3', 'convert button disabled in estimate', 'convert button disabled in estimate', 'Resolved', 'Changed the estimate into a job card after the customer approved it.', 'Opened the estimate
Entered the approval of the customer
Selected Make job card
Checked the lines', '2026-11-18'),
('Estimate', 'SIM-057-4', 'estimate approved but job card not created', 'estimate approved but job card not created', 'Closed', 'Changed the estimate into a job card after the customer approved it.', 'Opened the estimate
Entered the approval of the customer
Selected Make job card
Checked the lines', '2026-09-10'),
('Estimate', 'SIM-057-5', 'estimate lines not coming in job card', 'estimate lines not coming in job card', 'Resolved', 'Changed the estimate into a job card after the customer approved it.', 'Opened the estimate
Entered the approval of the customer
Selected Make job card
Checked the lines', '2026-09-29'),
('Estimate', 'SIM-058-1', 'estimate expired cannot use', 'estimate expired cannot use', 'Resolved', 'Entered a new validity date and saved the estimate again.', 'Opened the estimate
Saw that it is expired
Entered a new validity date
Checked the prices
Saved', '2026-10-18'),
('Estimate', 'SIM-058-2', 'estimate validity over', 'estimate validity over', 'Closed', 'Entered a new validity date and saved the estimate again.', 'Opened the estimate
Saw that it is expired
Entered a new validity date
Checked the prices
Saved', '2026-11-06'),
('Estimate', 'SIM-058-3', 'old estimate not opening for billing', 'old estimate not opening for billing', 'Resolved', 'Entered a new validity date and saved the estimate again.', 'Opened the estimate
Saw that it is expired
Entered a new validity date
Checked the prices
Saved', '2026-11-25'),
('Estimate', 'SIM-058-4', 'estimate date finished message', 'estimate date finished message', 'Closed', 'Entered a new validity date and saved the estimate again.', 'Opened the estimate
Saw that it is expired
Entered a new validity date
Checked the prices
Saved', '2026-09-17'),
('Estimate', 'SIM-058-5', 'how to renew estimate', 'how to renew estimate', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-06'),
('Estimate', 'SIM-059-1', 'estimate and invoice amount different', 'estimate and invoice amount different', 'Resolved', 'Added the tax to the estimate, so that it matched the invoice.', 'Opened the estimate
Saw that it was without tax
Selected Show with tax
Printed it again
Compared it with the invoice', '2026-10-25'),
('Estimate', 'SIM-059-2', 'estimate total not matching final bill', 'estimate total not matching final invoice', 'Closed', 'Added the tax to the estimate, so that it matched the invoice.', 'Opened the estimate
Saw that it was without tax
Selected Show with tax
Printed it again
Compared it with the invoice', '2026-11-13'),
('Estimate', 'SIM-059-3', 'tax not included in estimate', 'tax not included in estimate', 'Resolved', 'Added the tax to the estimate, so that it matched the invoice.', 'Opened the estimate
Saw that it was without tax
Selected Show with tax
Printed it again
Compared it with the invoice', '2026-09-05'),
('Estimate', 'SIM-059-4', 'customer complains bill is more than estimate', 'customer complains invoice is more than estimate', 'Closed', 'Added the tax to the estimate, so that it matched the invoice.', 'Opened the estimate
Saw that it was without tax
Selected Show with tax
Printed it again
Compared it with the invoice', '2026-09-24'),
('Estimate', 'SIM-059-5', 'estimate amount showing less', 'estimate amount showing less', 'Resolved', 'Added the tax to the estimate, so that it matched the invoice.', 'Opened the estimate
Saw that it was without tax
Selected Show with tax
Printed it again
Compared it with the invoice', '2026-10-13'),
('Additional work approval', 'SIM-060-1', 'customer not getting approval link', 'customer not getting approval link', 'Resolved', 'Sent the approval link to the correct mobile number of the customer.', 'Opened additional work
Saw that the number was wrong
Corrected the mobile number
Sent the link again
Saw the approval', '2026-11-01'),
('Additional work approval', 'SIM-060-2', 'additional work approval message not received', 'additional work approval message not received', 'Closed', 'Sent the approval link to the correct mobile number of the customer.', 'Opened additional work
Saw that the number was wrong
Corrected the mobile number
Sent the link again
Saw the approval', '2026-11-20'),
('Additional work approval', 'SIM-060-3', 'approval link not opening for customer', 'approval link not opening for customer', 'Resolved', 'Sent the approval link to the correct mobile number of the customer.', 'Opened additional work
Saw that the number was wrong
Corrected the mobile number
Sent the link again
Saw the approval', '2026-09-12'),
('Additional work approval', 'SIM-060-4', 'extra work approval sms not sent', 'extra work approval sms not sent', 'Closed', 'Sent the approval link to the correct mobile number of the customer.', 'Opened additional work
Saw that the number was wrong
Corrected the mobile number
Sent the link again
Saw the approval', '2026-10-01'),
('Additional work approval', 'SIM-060-5', 'approval link sent to wrong number', 'approval link sent to wrong number', 'Resolved', 'Sent the approval link to the correct mobile number of the customer.', 'Opened additional work
Saw that the number was wrong
Corrected the mobile number
Sent the link again
Saw the approval', '2026-10-20'),
('Additional work approval', 'SIM-061-1', 'customer approved on call but system shows pending', 'customer approved on call but system shows pending', 'Resolved', 'Entered the approval that the customer gave on the phone.', 'Opened additional work
Selected Approved by phone
Entered name and time
Saved
Continued the job', '2026-11-08'),
('Additional work approval', 'SIM-061-2', 'additional job pending for approval', 'additional job pending for approval', 'Closed', 'Entered the approval that the customer gave on the phone.', 'Opened additional work
Selected Approved by phone
Entered name and time
Saved
Continued the job', '2026-11-27'),
('Additional work approval', 'SIM-061-3', 'how to approve extra work manually', 'how to approve extra work manually', 'Resolved', 'Entered the approval that the customer gave on the phone.', 'Opened additional work
Selected Approved by phone
Entered name and time
Saved
Continued the job', '2026-09-19'),
('Additional work approval', 'SIM-061-4', 'extra work approved by phone not updated', 'extra work approved by phone not updated', 'Closed', 'Entered the approval that the customer gave on the phone.', 'Opened additional work
Selected Approved by phone
Entered name and time
Saved
Continued the job', '2026-10-08'),
('Additional work approval', 'SIM-061-5', 'work stopped because approval is pending', 'work stopped because approval is pending', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-27'),
('Quality check', 'SIM-062-1', 'final inspection not saving', 'final inspection not saving', 'Resolved', 'Completed the open check points and saved the final inspection.', 'Opened the final inspection
Found two check points open
Completed them
Saved the inspection', '2026-11-15'),
('Quality check', 'SIM-062-2', 'quality check pending cannot make bill', 'quality check pending cannot make invoice', 'Closed', 'Completed the open check points and saved the final inspection.', 'Opened the final inspection
Found two check points open
Completed them
Saved the inspection', '2026-09-07'),
('Quality check', 'SIM-062-3', 'inspection checklist incomplete error', 'inspection checklist incomplete error', 'Resolved', 'Completed the open check points and saved the final inspection.', 'Opened the final inspection
Found two check points open
Completed them
Saved the inspection', '2026-09-26'),
('Quality check', 'SIM-062-4', 'final check submit button not working', 'final check submit button not working', 'Closed', 'Completed the open check points and saved the final inspection.', 'Opened the final inspection
Found two check points open
Completed them
Saved the inspection', '2026-10-15'),
('Quality check', 'SIM-062-5', 'qc not completed message in invoice', 'qc not completed message in invoice', 'Resolved', 'Completed the open check points and saved the final inspection.', 'Opened the final inspection
Found two check points open
Completed them
Saved the inspection', '2026-11-03'),
('Quality check', 'SIM-063-1', 'quality check failed how to send back to technician', 'quality check failed how to send back to technician', 'Resolved', 'Sent the job back to the technician with the reason.', 'Opened the final inspection
Marked the failed point
Selected Send back
Entered the reason
Allocated the technician', '2026-11-22'),
('Quality check', 'SIM-063-2', 'rework after final inspection', 'rework after final inspection', 'Closed', 'Sent the job back to the technician with the reason.', 'Opened the final inspection
Marked the failed point
Selected Send back
Entered the reason
Allocated the technician', '2026-09-14'),
('Quality check', 'SIM-063-3', 'inspection failed job not going back', 'inspection failed job not going back', 'Resolved', 'Sent the job back to the technician with the reason.', 'Opened the final inspection
Marked the failed point
Selected Send back
Entered the reason
Allocated the technician', '2026-10-03'),
('Quality check', 'SIM-063-4', 'car failed in test drive', 'car failed in test drive', 'Closed', 'Sent the job back to the technician with the reason.', 'Opened the final inspection
Marked the failed point
Selected Send back
Entered the reason
Allocated the technician', '2026-10-22'),
('Quality check', 'SIM-063-5', 'return job to workshop from qc', 'return job to workshop from qc', 'Resolved', 'Sent the job back to the technician with the reason.', 'Opened the final inspection
Marked the failed point
Selected Send back
Entered the reason
Allocated the technician', '2026-11-10'),
('Gate pass', 'SIM-064-1', 'gate pass not generated after payment', 'gate pass not generated after payment', 'Resolved', 'Posted the payment and made the gate pass.', 'Opened the gate pass
Saw that a payment is open
Opened the receipt
Posted it against the invoice
Made the gate pass', '2026-09-02'),
('Gate pass', 'SIM-064-2', 'gate pass error amount due', 'gate pass error amount due', 'Closed', 'Posted the payment and made the gate pass.', 'Opened the gate pass
Saw that a payment is open
Opened the receipt
Posted it against the invoice
Made the gate pass', '2026-09-21'),
('Gate pass', 'SIM-064-3', 'gate pass blocked invoice unpaid', 'gate pass blocked invoice unpaid', 'Resolved', 'Posted the payment and made the gate pass.', 'Opened the gate pass
Saw that a payment is open
Opened the receipt
Posted it against the invoice
Made the gate pass', '2026-10-10'),
('Gate pass', 'SIM-064-4', 'customer paid but gate pass not coming', 'customer paid but gate pass not coming', 'Closed', 'Posted the payment and made the gate pass.', 'Opened the gate pass
Saw that a payment is open
Opened the receipt
Posted it against the invoice
Made the gate pass', '2026-10-29'),
('Gate pass', 'SIM-064-5', 'exit pass not created balance showing', 'exit pass not created balance showing', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-17'),
('Gate pass', 'SIM-065-1', 'gate pass print not coming', 'gate pass print not coming', 'Resolved', 'Printed the gate pass again from the list of gate passes.', 'Opened the list of gate passes
Searched the vehicle
Selected Print again
Gave it to the customer', '2026-09-09'),
('Gate pass', 'SIM-065-2', 'gate pass lost need another print', 'gate pass lost need another print', 'Closed', 'Printed the gate pass again from the list of gate passes.', 'Opened the list of gate passes
Searched the vehicle
Selected Print again
Gave it to the customer', '2026-09-28'),
('Gate pass', 'SIM-065-3', 'reprint gate pass', 'reprint gate pass', 'Resolved', 'Printed the gate pass again from the list of gate passes.', 'Opened the list of gate passes
Searched the vehicle
Selected Print again
Gave it to the customer', '2026-10-17'),
('Gate pass', 'SIM-065-4', 'gate pass printed without vehicle number', 'gate pass printed without vehicle number', 'Closed', 'Printed the gate pass again from the list of gate passes.', 'Opened the list of gate passes
Searched the vehicle
Selected Print again
Gave it to the customer', '2026-11-05'),
('Gate pass', 'SIM-065-5', 'duplicate copy of gate pass required', 'duplicate copy of gate pass required', 'Resolved', 'Printed the gate pass again from the list of gate passes.', 'Opened the list of gate passes
Searched the vehicle
Selected Print again
Gave it to the customer', '2026-11-24'),
('Gate pass', 'SIM-066-1', 'gate pass for test drive', 'gate pass for test drive', 'Resolved', 'Made a temporary gate pass for the test drive.', 'Opened the gate pass
Selected Temporary
Entered test drive and the driver
Printed it
Closed it after the return', '2026-09-16'),
('Gate pass', 'SIM-066-2', 'vehicle going out for trial gate pass not possible', 'vehicle going out for trial gate pass not possible', 'Closed', 'Made a temporary gate pass for the test drive.', 'Opened the gate pass
Selected Temporary
Entered test drive and the driver
Printed it
Closed it after the return', '2026-10-05'),
('Gate pass', 'SIM-066-3', 'temporary gate pass option', 'temporary gate pass option', 'Resolved', 'Made a temporary gate pass for the test drive.', 'Opened the gate pass
Selected Temporary
Entered test drive and the driver
Printed it
Closed it after the return', '2026-10-24'),
('Gate pass', 'SIM-066-4', 'how to take car out without invoice', 'how to take car out without invoice', 'Closed', 'Made a temporary gate pass for the test drive.', 'Opened the gate pass
Selected Temporary
Entered test drive and the driver
Printed it
Closed it after the return', '2026-11-12'),
('Gate pass', 'SIM-066-5', 'outside work vehicle exit pass', 'outside work vehicle exit pass', 'Resolved', 'Made a temporary gate pass for the test drive.', 'Opened the gate pass
Selected Temporary
Entered test drive and the driver
Printed it
Closed it after the return', '2026-09-04'),
('Service reminder', 'SIM-067-1', 'service reminder sms not going', 'service reminder sms not going', 'Resolved', 'Corrected the mobile number and sent the reminder again.', 'Opened the reminder list
Saw the failed messages
Corrected the mobile numbers
Sent them again', '2026-09-23'),
('Service reminder', 'SIM-067-2', 'customer not receiving service message', 'customer not receiving service message', 'Closed', 'Corrected the mobile number and sent the reminder again.', 'Opened the reminder list
Saw the failed messages
Corrected the mobile numbers
Sent them again', '2026-10-12'),
('Service reminder', 'SIM-067-3', 'reminder message failed status', 'reminder message failed status', 'Resolved', 'Corrected the mobile number and sent the reminder again.', 'Opened the reminder list
Saw the failed messages
Corrected the mobile numbers
Sent them again', '2026-10-31'),
('Service reminder', 'SIM-067-4', 'next service sms not delivered', 'next service sms not delivered', 'Closed', 'Corrected the mobile number and sent the reminder again.', 'Opened the reminder list
Saw the failed messages
Corrected the mobile numbers
Sent them again', '2026-11-19'),
('Service reminder', 'SIM-067-5', 'reminder sent to old mobile number', 'reminder sent to old mobile number', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-11'),
('Service reminder', 'SIM-068-1', 'wrong next service date', 'wrong next service date', 'Resolved', 'Set the correct next service date from the last visit.', 'Opened the vehicle
Saw the wrong next service date
Compared it with the last visit
Entered the correct date
Saved', '2026-09-30'),
('Service reminder', 'SIM-068-2', 'reminder came just after service', 'reminder came just after service', 'Closed', 'Set the correct next service date from the last visit.', 'Opened the vehicle
Saw the wrong next service date
Compared it with the last visit
Entered the correct date
Saved', '2026-10-19'),
('Service reminder', 'SIM-068-3', 'next service due date not updated', 'next service due date not updated', 'Resolved', 'Set the correct next service date from the last visit.', 'Opened the vehicle
Saw the wrong next service date
Compared it with the last visit
Entered the correct date
Saved', '2026-11-07'),
('Service reminder', 'SIM-068-4', 'service due showing for car serviced last week', 'service due showing for car serviced last week', 'Closed', 'Set the correct next service date from the last visit.', 'Opened the vehicle
Saw the wrong next service date
Compared it with the last visit
Entered the correct date
Saved', '2026-11-26'),
('Service reminder', 'SIM-068-5', 'reminder list has already serviced vehicles', 'reminder list has already serviced vehicles', 'Resolved', 'Set the correct next service date from the last visit.', 'Opened the vehicle
Saw the wrong next service date
Compared it with the last visit
Entered the correct date
Saved', '2026-09-18'),
('Free service', 'SIM-069-1', 'free service coupon not accepting', 'free service coupon not accepting', 'Resolved', 'Entered the sale date of the vehicle, so that the coupon was accepted.', 'Opened the free service
Saw that the sale date was missing
Entered it from the sale invoice
Selected the coupon
Saved', '2026-10-07'),
('Free service', 'SIM-069-2', 'first free service not available', 'first free service not available', 'Closed', 'Entered the sale date of the vehicle, so that the coupon was accepted.', 'Opened the free service
Saw that the sale date was missing
Entered it from the sale invoice
Selected the coupon
Saved', '2026-10-26'),
('Free service', 'SIM-069-3', 'free service not showing for new car', 'free service not showing for new car', 'Resolved', 'Entered the sale date of the vehicle, so that the coupon was accepted.', 'Opened the free service
Saw that the sale date was missing
Entered it from the sale invoice
Selected the coupon
Saved', '2026-11-14'),
('Free service', 'SIM-069-4', 'coupon rejected sale date missing', 'coupon rejected sale date missing', 'Closed', 'Entered the sale date of the vehicle, so that the coupon was accepted.', 'Opened the free service
Saw that the sale date was missing
Entered it from the sale invoice
Selected the coupon
Saved', '2026-09-06'),
('Free service', 'SIM-069-5', 'free service eligibility error', 'free service eligibility error', 'Resolved', 'Entered the sale date of the vehicle, so that the coupon was accepted.', 'Opened the free service
Saw that the sale date was missing
Entered it from the sale invoice
Selected the coupon
Saved', '2026-09-25'),
('Free service', 'SIM-070-1', 'free service period expired', 'free service period expired', 'Resolved', 'Changed the job card to paid service, because the time limit for the free service was over.', 'Opened the free service
Saw that the limit of days is over
Told the customer
Changed the job card to paid service', '2026-10-14'),
('Free service', 'SIM-070-2', 'second free service not allowed days over', 'second free service not allowed days over', 'Closed', 'Changed the job card to paid service, because the time limit for the free service was over.', 'Opened the free service
Saw that the limit of days is over
Told the customer
Changed the job card to paid service', '2026-11-02'),
('Free service', 'SIM-070-3', 'free service km limit crossed', 'free service km limit crossed', 'Resolved', 'Changed the job card to paid service, because the time limit for the free service was over.', 'Opened the free service
Saw that the limit of days is over
Told the customer
Changed the job card to paid service', '2026-11-21'),
('Free service', 'SIM-070-4', 'coupon expired for free service', 'coupon expired for free service', 'Closed', 'Changed the job card to paid service, because the time limit for the free service was over.', 'Opened the free service
Saw that the limit of days is over
Told the customer
Changed the job card to paid service', '2026-09-13'),
('Free service', 'SIM-070-5', 'late for free service system not allowing', 'late for free service system not allowing', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-02'),
('Body and paint', 'SIM-071-1', 'body shop stage not moving', 'body shop stage not moving', 'Resolved', 'Completed the denting stage, so that the paint stage could start.', 'Opened body and paint
Saw that the denting stage was open
Completed it
Started the paint stage', '2026-10-21'),
('Body and paint', 'SIM-071-2', 'cannot start painting stage', 'cannot start painting stage', 'Closed', 'Completed the denting stage, so that the paint stage could start.', 'Opened body and paint
Saw that the denting stage was open
Completed it
Started the paint stage', '2026-11-09'),
('Body and paint', 'SIM-071-3', 'paint job stage not changing', 'paint job stage not changing', 'Resolved', 'Completed the denting stage, so that the paint stage could start.', 'Opened body and paint
Saw that the denting stage was open
Completed it
Started the paint stage', '2026-09-01'),
('Body and paint', 'SIM-071-4', 'denting completed but next stage not opening', 'denting completed but next stage not opening', 'Closed', 'Completed the denting stage, so that the paint stage could start.', 'Opened body and paint
Saw that the denting stage was open
Completed it
Started the paint stage', '2026-09-20'),
('Body and paint', 'SIM-071-5', 'body repair status not updating', 'body repair status not updating', 'Resolved', 'Completed the denting stage, so that the paint stage could start.', 'Opened body and paint
Saw that the denting stage was open
Completed it
Started the paint stage', '2026-10-09'),
('Body and paint', 'SIM-072-1', 'paint material cost not coming in bill', 'paint material cost not coming in invoice', 'Resolved', 'Added the paint material to the job, so that it was in the bill.', 'Opened body and paint
Saw that no material was entered
Added panels and paint material
Checked the bill', '2026-10-28'),
('Body and paint', 'SIM-072-2', 'paint charges missing in invoice', 'paint charges missing in invoice', 'Closed', 'Added the paint material to the job, so that it was in the bill.', 'Opened body and paint
Saw that no material was entered
Added panels and paint material
Checked the bill', '2026-11-16'),
('Body and paint', 'SIM-072-3', 'painting material not added', 'painting material not added', 'Resolved', 'Added the paint material to the job, so that it was in the bill.', 'Opened body and paint
Saw that no material was entered
Added panels and paint material
Checked the bill', '2026-09-08'),
('Body and paint', 'SIM-072-4', 'panel wise paint rate not showing', 'panel wise paint rate not showing', 'Closed', 'Added the paint material to the job, so that it was in the bill.', 'Opened body and paint
Saw that no material was entered
Added panels and paint material
Checked the bill', '2026-09-27'),
('Body and paint', 'SIM-072-5', 'body shop consumables not billed', 'body shop consumables not billed', 'Resolved', 'Added the paint material to the job, so that it was in the bill.', 'Opened body and paint
Saw that no material was entered
Added panels and paint material
Checked the bill', '2026-10-16'),
('Insurance claim', 'SIM-073-1', 'insurance claim documents pending', 'insurance claim documents pending', 'Resolved', 'Uploaded the missing survey report and sent the claim again.', 'Opened the insurance claim
Saw that the survey report was missing
Uploaded it
Sent the claim again', '2026-11-04'),
('Insurance claim', 'SIM-073-2', 'survey report not uploaded in claim', 'survey report not uploaded in claim', 'Closed', 'Uploaded the missing survey report and sent the claim again.', 'Opened the insurance claim
Saw that the survey report was missing
Uploaded it
Sent the claim again', '2026-11-23'),
('Insurance claim', 'SIM-073-3', 'claim rejected missing document', 'claim rejected missing document', 'Resolved', 'Uploaded the missing survey report and sent the claim again.', 'Opened the insurance claim
Saw that the survey report was missing
Uploaded it
Sent the claim again', '2026-09-15'),
('Insurance claim', 'SIM-073-4', 'insurance claim not submitted', 'insurance claim not submitted', 'Closed', 'Uploaded the missing survey report and sent the claim again.', 'Opened the insurance claim
Saw that the survey report was missing
Uploaded it
Sent the claim again', '2026-10-04'),
('Insurance claim', 'SIM-073-5', 'surveyor report attach error', 'surveyor report attach error', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-23'),
('Insurance claim', 'SIM-074-1', 'insurance approved amount less than bill', 'insurance approved amount less than invoice', 'Resolved', 'Entered the amount that the insurer approved and split the bill.', 'Opened the insurance claim
Entered the approved amount
Saw the share of the customer
Made two invoices', '2026-11-11'),
('Insurance claim', 'SIM-074-2', 'customer share and insurance share not splitting', 'customer share and insurance share not splitting', 'Closed', 'Entered the amount that the insurer approved and split the bill.', 'Opened the insurance claim
Entered the approved amount
Saw the share of the customer
Made two invoices', '2026-09-03'),
('Insurance claim', 'SIM-074-3', 'how to make two bills in insurance job', 'how to make two bills in insurance job', 'Resolved', 'Entered the amount that the insurer approved and split the bill.', 'Opened the insurance claim
Entered the approved amount
Saw the share of the customer
Made two invoices', '2026-09-22'),
('Insurance claim', 'SIM-074-4', 'depreciation amount not coming in claim', 'depreciation amount not coming in claim', 'Closed', 'Entered the amount that the insurer approved and split the bill.', 'Opened the insurance claim
Entered the approved amount
Saw the share of the customer
Made two invoices', '2026-10-11'),
('Insurance claim', 'SIM-074-5', 'difference amount to be paid by customer', 'difference amount to be paid by customer', 'Resolved', 'Entered the amount that the insurer approved and split the bill.', 'Opened the insurance claim
Entered the approved amount
Saw the share of the customer
Made two invoices', '2026-10-30'),
('Insurance claim', 'SIM-075-1', 'policy number not accepted', 'policy number not accepted', 'Resolved', 'Entered the correct policy number and its end date.', 'Opened the insurance claim
Saw that the policy is not valid
Checked the policy paper
Entered number and end date
Saved', '2026-11-18'),
('Insurance claim', 'SIM-075-2', 'insurance policy expired message', 'insurance policy expired message', 'Closed', 'Entered the correct policy number and its end date.', 'Opened the insurance claim
Saw that the policy is not valid
Checked the policy paper
Entered number and end date
Saved', '2026-09-10'),
('Insurance claim', 'SIM-075-3', 'wrong insurance company selected', 'wrong insurance company selected', 'Resolved', 'Entered the correct policy number and its end date.', 'Opened the insurance claim
Saw that the policy is not valid
Checked the policy paper
Entered number and end date
Saved', '2026-09-29'),
('Insurance claim', 'SIM-075-4', 'policy details not found', 'policy details not found', 'Closed', 'Entered the correct policy number and its end date.', 'Opened the insurance claim
Saw that the policy is not valid
Checked the policy paper
Entered number and end date
Saved', '2026-10-18'),
('Insurance claim', 'SIM-075-5', 'cashless not available policy invalid', 'cashless not available policy invalid', 'Resolved', 'Entered the correct policy number and its end date.', 'Opened the insurance claim
Saw that the policy is not valid
Checked the policy paper
Entered number and end date
Saved', '2026-11-06'),
('Warranty', 'SIM-076-1', 'warranty claim rejected photo missing', 'warranty claim rejected photo missing', 'Resolved', 'Added the photo of the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason photo missing
Added the photo
Sent the claim again', '2026-11-25'),
('Warranty', 'SIM-076-2', 'claim returned need part photo', 'claim returned need part photo', 'Closed', 'Added the photo of the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason photo missing
Added the photo
Sent the claim again', '2026-09-17'),
('Warranty', 'SIM-076-3', 'warranty image not attached', 'warranty image not attached', 'Resolved', 'Added the photo of the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason photo missing
Added the photo
Sent the claim again', '2026-10-06'),
('Warranty', 'SIM-076-4', 'claim rejected without evidence', 'claim rejected without evidence', 'Closed', 'Added the photo of the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason photo missing
Added the photo
Sent the claim again', '2026-10-25'),
('Warranty', 'SIM-076-5', 'warranty claim asks for picture of failed part', 'warranty claim asks for picture of failed part', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-13'),
('Warranty', 'SIM-077-1', 'warranty claim rejected wrong labour code', 'warranty claim rejected wrong labour code', 'Resolved', 'Entered the correct labour code for the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason labour code does not match the part
Searched the correct code
Entered it
Sent the claim again', '2026-09-05'),
('Warranty', 'SIM-077-2', 'labour operation not matching with part in claim', 'labour operation not matching with part in claim', 'Closed', 'Entered the correct labour code for the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason labour code does not match the part
Searched the correct code
Entered it
Sent the claim again', '2026-09-24'),
('Warranty', 'SIM-077-3', 'claim error operation code invalid', 'claim error operation code invalid', 'Resolved', 'Entered the correct labour code for the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason labour code does not match the part
Searched the correct code
Entered it
Sent the claim again', '2026-10-13'),
('Warranty', 'SIM-077-4', 'warranty labour hours not accepted', 'warranty labour hours not accepted', 'Closed', 'Entered the correct labour code for the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason labour code does not match the part
Searched the correct code
Entered it
Sent the claim again', '2026-11-01'),
('Warranty', 'SIM-077-5', 'claim returned causal part and labour mismatch', 'claim returned causal part and labour mismatch', 'Resolved', 'Entered the correct labour code for the failed part and sent the claim again.', 'Opened the warranty claim
Read the reason labour code does not match the part
Searched the correct code
Entered it
Sent the claim again', '2026-11-20'),
('Warranty', 'SIM-078-1', 'vehicle not in warranty message', 'vehicle not in warranty message', 'Resolved', 'Changed the job to paid repair, because the warranty time was over.', 'Opened the vehicle
Checked the sale date and the kilometres
Saw that the warranty is over
Told the customer
Changed the job to paid', '2026-09-12'),
('Warranty', 'SIM-078-2', 'warranty expired claim not possible', 'warranty expired claim not possible', 'Closed', 'Changed the job to paid repair, because the warranty time was over.', 'Opened the vehicle
Checked the sale date and the kilometres
Saw that the warranty is over
Told the customer
Changed the job to paid', '2026-10-01'),
('Warranty', 'SIM-078-3', 'warranty period over by few days', 'warranty period over by few days', 'Resolved', 'Changed the job to paid repair, because the warranty time was over.', 'Opened the vehicle
Checked the sale date and the kilometres
Saw that the warranty is over
Told the customer
Changed the job to paid', '2026-10-20'),
('Warranty', 'SIM-078-4', 'system shows out of warranty', 'system shows out of warranty', 'Closed', 'Changed the job to paid repair, because the warranty time was over.', 'Opened the vehicle
Checked the sale date and the kilometres
Saw that the warranty is over
Told the customer
Changed the job to paid', '2026-11-08'),
('Warranty', 'SIM-078-5', 'extended warranty not showing for vehicle', 'extended warranty not showing for vehicle', 'Resolved', 'Changed the job to paid repair, because the warranty time was over.', 'Opened the vehicle
Checked the sale date and the kilometres
Saw that the warranty is over
Told the customer
Changed the job to paid', '2026-11-27'),
('Warranty', 'SIM-079-1', 'warranty claim submission time over', 'warranty claim submission time over', 'Resolved', 'Sent the claim within the allowed days after asking for an extension.', 'Opened the warranty claim
Saw that the last day has passed
Asked the claims team for an extension
Sent the claim again', '2026-09-19'),
('Warranty', 'SIM-079-2', 'late warranty claim not accepting', 'late warranty claim not accepting', 'Closed', 'Sent the claim within the allowed days after asking for an extension.', 'Opened the warranty claim
Saw that the last day has passed
Asked the claims team for an extension
Sent the claim again', '2026-10-08'),
('Warranty', 'SIM-079-3', 'claim days exceeded', 'claim days exceeded', 'Resolved', 'Sent the claim within the allowed days after asking for an extension.', 'Opened the warranty claim
Saw that the last day has passed
Asked the claims team for an extension
Sent the claim again', '2026-10-27'),
('Warranty', 'SIM-079-4', 'old job card claim not going', 'old job card claim not going', 'Closed', 'Sent the claim within the allowed days after asking for an extension.', 'Opened the warranty claim
Saw that the last day has passed
Asked the claims team for an extension
Sent the claim again', '2026-11-15'),
('Warranty', 'SIM-079-5', 'warranty claim last date crossed', 'warranty claim last date crossed', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-07'),
('Warranty', 'SIM-080-1', 'warranty part return tag not printing', 'warranty part return tag not printing', 'Resolved', 'Printed the tag for the failed part and sent the part back.', 'Opened warranty parts
Selected the claim
Printed the tag
Fixed it on the part
Entered the dispatch number', '2026-09-26'),
('Warranty', 'SIM-080-2', 'old part to be sent back to company', 'old part to be sent back to company', 'Closed', 'Printed the tag for the failed part and sent the part back.', 'Opened warranty parts
Selected the claim
Printed the tag
Fixed it on the part
Entered the dispatch number', '2026-10-15'),
('Warranty', 'SIM-080-3', 'failed part dispatch entry', 'failed part dispatch entry', 'Resolved', 'Printed the tag for the failed part and sent the part back.', 'Opened warranty parts
Selected the claim
Printed the tag
Fixed it on the part
Entered the dispatch number', '2026-11-03'),
('Warranty', 'SIM-080-4', 'warranty scrap part pending', 'warranty scrap part pending', 'Closed', 'Printed the tag for the failed part and sent the part back.', 'Opened warranty parts
Selected the claim
Printed the tag
Fixed it on the part
Entered the dispatch number', '2026-11-22'),
('Warranty', 'SIM-080-5', 'part return pending for approved claim', 'part return pending for approved claim', 'Resolved', 'Printed the tag for the failed part and sent the part back.', 'Opened warranty parts
Selected the claim
Printed the tag
Fixed it on the part
Entered the dispatch number', '2026-09-14'),
('Recall campaign', 'SIM-081-1', 'campaign not showing for vehicle', 'campaign not showing for vehicle', 'Resolved', 'Searched the campaign by chassis number and added it to the job card.', 'Opened recall campaigns
Entered the chassis number
Found the open campaign
Added it to the job card', '2026-10-03'),
('Recall campaign', 'SIM-081-2', 'recall job not coming in job card', 'recall job not coming in job card', 'Closed', 'Searched the campaign by chassis number and added it to the job card.', 'Opened recall campaigns
Entered the chassis number
Found the open campaign
Added it to the job card', '2026-10-22'),
('Recall campaign', 'SIM-081-3', 'open campaign alert missing', 'open campaign alert missing', 'Resolved', 'Searched the campaign by chassis number and added it to the job card.', 'Opened recall campaigns
Entered the chassis number
Found the open campaign
Added it to the job card', '2026-11-10'),
('Recall campaign', 'SIM-081-4', 'company campaign not found', 'company campaign not found', 'Closed', 'Searched the campaign by chassis number and added it to the job card.', 'Opened recall campaigns
Entered the chassis number
Found the open campaign
Added it to the job card', '2026-09-02'),
('Recall campaign', 'SIM-081-5', 'free replacement campaign not adding', 'free replacement campaign not adding', 'Resolved', 'Searched the campaign by chassis number and added it to the job card.', 'Opened recall campaigns
Entered the chassis number
Found the open campaign
Added it to the job card', '2026-09-21'),
('AMC and package', 'SIM-082-1', 'amc not applying in job card', 'amc not applying in job card', 'Resolved', 'Activated the package after posting its payment.', 'Opened customer packages
Saw that the payment was not posted
Posted it
Activated the package
Added it to the job card', '2026-10-10'),
('AMC and package', 'SIM-082-2', 'maintenance package not active', 'maintenance package not active', 'Closed', 'Activated the package after posting its payment.', 'Opened customer packages
Saw that the payment was not posted
Posted it
Activated the package
Added it to the job card', '2026-10-29'),
('AMC and package', 'SIM-082-3', 'service package bought but not showing', 'service package bought but not showing', 'Resolved', 'Activated the package after posting its payment.', 'Opened customer packages
Saw that the payment was not posted
Posted it
Activated the package
Added it to the job card', '2026-11-17'),
('AMC and package', 'SIM-082-4', 'package benefit not coming in bill', 'package benefit not coming in invoice', 'Closed', 'Activated the package after posting its payment.', 'Opened customer packages
Saw that the payment was not posted
Posted it
Activated the package
Added it to the job card', '2026-09-09'),
('AMC and package', 'SIM-082-5', 'annual contract not linked to vehicle', 'annual contract not linked to vehicle', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-28'),
('AMC and package', 'SIM-083-1', 'package services finished', 'package services finished', 'Resolved', 'Told the customer that all services of the package are used.', 'Opened customer packages
Saw the number of services left
Saw that all were used
Offered a renewal', '2026-10-17'),
('AMC and package', 'SIM-083-2', 'amc balance zero', 'amc balance zero', 'Closed', 'Told the customer that all services of the package are used.', 'Opened customer packages
Saw the number of services left
Saw that all were used
Offered a renewal', '2026-11-05'),
('AMC and package', 'SIM-083-3', 'no free labour left in package', 'no free labour left in package', 'Resolved', 'Told the customer that all services of the package are used.', 'Opened customer packages
Saw the number of services left
Saw that all were used
Offered a renewal', '2026-11-24'),
('AMC and package', 'SIM-083-4', 'package visits exhausted', 'package visits exhausted', 'Closed', 'Told the customer that all services of the package are used.', 'Opened customer packages
Saw the number of services left
Saw that all were used
Offered a renewal', '2026-09-16'),
('AMC and package', 'SIM-083-5', 'amc expired renewal required', 'amc expired renewal required', 'Resolved', 'Told the customer that all services of the package are used.', 'Opened customer packages
Saw the number of services left
Saw that all were used
Offered a renewal', '2026-10-05'),
('Outside work', 'SIM-084-1', 'vendor bill not coming in job card', 'vendor invoice not coming in job card', 'Resolved', 'Entered the invoice of the vendor in the outside work order.', 'Opened the outside work order
Entered the vendor invoice number and amount
Saved it
Saw the cost on the job card', '2026-10-24'),
('Outside work', 'SIM-084-2', 'outside work cost missing', 'outside work cost missing', 'Closed', 'Entered the invoice of the vendor in the outside work order.', 'Opened the outside work order
Entered the vendor invoice number and amount
Saved it
Saw the cost on the job card', '2026-11-12'),
('Outside work', 'SIM-084-3', 'sublet invoice not added', 'sublet invoice not added', 'Resolved', 'Entered the invoice of the vendor in the outside work order.', 'Opened the outside work order
Entered the vendor invoice number and amount
Saved it
Saw the cost on the job card', '2026-09-04'),
('Outside work', 'SIM-084-4', 'lathe work bill entry', 'lathe work invoice entry', 'Closed', 'Entered the invoice of the vendor in the outside work order.', 'Opened the outside work order
Entered the vendor invoice number and amount
Saved it
Saw the cost on the job card', '2026-09-23'),
('Outside work', 'SIM-084-5', 'outside vendor amount not showing', 'outside vendor amount not showing', 'Resolved', 'Entered the invoice of the vendor in the outside work order.', 'Opened the outside work order
Entered the vendor invoice number and amount
Saved it
Saw the cost on the job card', '2026-10-12'),
('Outside work', 'SIM-085-1', 'part sent outside not received in system', 'part sent outside not received in system', 'Resolved', 'Did the inward entry against the outside work order.', 'Opened the outside work order
Saw that the part is still outside
Did the inward entry
Checked the part
Closed the order', '2026-10-31'),
('Outside work', 'SIM-085-2', 'outside work order still open', 'outside work order still open', 'Closed', 'Did the inward entry against the outside work order.', 'Opened the outside work order
Saw that the part is still outside
Did the inward entry
Checked the part
Closed the order', '2026-11-19'),
('Outside work', 'SIM-085-3', 'inward entry pending from vendor', 'inward entry pending from vendor', 'Resolved', 'Did the inward entry against the outside work order.', 'Opened the outside work order
Saw that the part is still outside
Did the inward entry
Checked the part
Closed the order', '2026-09-11'),
('Outside work', 'SIM-085-4', 'vendor returned part but status outside', 'vendor returned part but status outside', 'Closed', 'Did the inward entry against the outside work order.', 'Opened the outside work order
Saw that the part is still outside
Did the inward entry
Checked the part
Closed the order', '2026-09-30'),
('Outside work', 'SIM-085-5', 'sublet job not closing', 'sublet job not closing', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-19'),
('Breakdown and towing', 'SIM-086-1', 'tow truck not getting assigned', 'tow truck not getting assigned', 'Resolved', 'Assigned another tow vehicle that was free.', 'Opened the breakdown
Saw that the tow vehicle was busy
Selected a free one
Told the customer the time', '2026-11-07'),
('Breakdown and towing', 'SIM-086-2', 'breakdown call no driver available', 'breakdown call no driver available', 'Closed', 'Assigned another tow vehicle that was free.', 'Opened the breakdown
Saw that the tow vehicle was busy
Selected a free one
Told the customer the time', '2026-11-26'),
('Breakdown and towing', 'SIM-086-3', 'towing vehicle not showing in list', 'towing vehicle not showing in list', 'Resolved', 'Assigned another tow vehicle that was free.', 'Opened the breakdown
Saw that the tow vehicle was busy
Selected a free one
Told the customer the time', '2026-09-18'),
('Breakdown and towing', 'SIM-086-4', 'assign button not working in breakdown', 'assign button not working in breakdown', 'Closed', 'Assigned another tow vehicle that was free.', 'Opened the breakdown
Saw that the tow vehicle was busy
Selected a free one
Told the customer the time', '2026-10-07'),
('Breakdown and towing', 'SIM-086-5', 'breakdown request pending', 'breakdown request pending', 'Resolved', 'Assigned another tow vehicle that was free.', 'Opened the breakdown
Saw that the tow vehicle was busy
Selected a free one
Told the customer the time', '2026-10-26'),
('Repeat complaint', 'SIM-087-1', 'same complaint again how to make free job', 'same complaint again how to make free job', 'Resolved', 'Marked the job card as repeat repair, so that the labour was free.', 'Opened the job card
Linked the last job card
Selected Repeat repair
Saw the labour at zero
Saved', '2026-11-14'),
('Repeat complaint', 'SIM-087-2', 'repeat repair charged to customer', 'repeat repair charged to customer', 'Closed', 'Marked the job card as repeat repair, so that the labour was free.', 'Opened the job card
Linked the last job card
Selected Repeat repair
Saw the labour at zero
Saved', '2026-09-06'),
('Repeat complaint', 'SIM-087-3', 'rework job card labour not zero', 'rework job card labour not zero', 'Resolved', 'Marked the job card as repeat repair, so that the labour was free.', 'Opened the job card
Linked the last job card
Selected Repeat repair
Saw the labour at zero
Saved', '2026-09-25'),
('Repeat complaint', 'SIM-087-4', 'customer came back with same problem', 'customer came back with same problem', 'Closed', 'Marked the job card as repeat repair, so that the labour was free.', 'Opened the job card
Linked the last job card
Selected Repeat repair
Saw the labour at zero
Saved', '2026-10-14'),
('Repeat complaint', 'SIM-087-5', 'repeat job option not coming', 'repeat job option not coming', 'Resolved', 'Marked the job card as repeat repair, so that the labour was free.', 'Opened the job card
Linked the last job card
Selected Repeat repair
Saw the labour at zero
Saved', '2026-11-02'),
('Express service', 'SIM-088-1', 'express bay showing busy', 'express bay showing busy', 'Resolved', 'Freed the bay whose last job was still open.', 'Opened express service
Saw that all bays are busy
Found a finished job that was still open
Closed it
Booked the bay', '2026-11-21'),
('Express service', 'SIM-088-2', 'quick service slot not available', 'quick service slot not available', 'Closed', 'Freed the bay whose last job was still open.', 'Opened express service
Saw that all bays are busy
Found a finished job that was still open
Closed it
Booked the bay', '2026-09-13'),
('Express service', 'SIM-088-3', 'express service cannot be booked', 'express service cannot be booked', 'Resolved', 'Freed the bay whose last job was still open.', 'Opened express service
Saw that all bays are busy
Found a finished job that was still open
Closed it
Booked the bay', '2026-10-02'),
('Express service', 'SIM-088-4', 'fast bay blocked by completed job', 'fast bay blocked by completed job', 'Closed', 'Freed the bay whose last job was still open.', 'Opened express service
Saw that all bays are busy
Found a finished job that was still open
Closed it
Booked the bay', '2026-10-21'),
('Express service', 'SIM-088-5', 'express service timer still running', 'express service timer still running', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-09'),
('Customer master', 'SIM-089-1', 'duplicate customer in system', 'duplicate customer in system', 'Resolved', 'Merged the two entries of the same customer.', 'Searched the mobile number
Found two entries
Selected Merge
Kept the entry with the GSTIN
Saved', '2026-09-01'),
('Customer master', 'SIM-089-2', 'same customer two times', 'same customer two times', 'Closed', 'Merged the two entries of the same customer.', 'Searched the mobile number
Found two entries
Selected Merge
Kept the entry with the GSTIN
Saved', '2026-09-20'),
('Customer master', 'SIM-089-3', 'customer already exists with this mobile number', 'customer already exists with this mobile number', 'Resolved', 'Merged the two entries of the same customer.', 'Searched the mobile number
Found two entries
Selected Merge
Kept the entry with the GSTIN
Saved', '2026-10-09'),
('Customer master', 'SIM-089-4', 'merge customer accounts', 'merge customer accounts', 'Closed', 'Merged the two entries of the same customer.', 'Searched the mobile number
Found two entries
Selected Merge
Kept the entry with the GSTIN
Saved', '2026-10-28'),
('Customer master', 'SIM-089-5', 'two customer codes for one person', 'two customer codes for one person', 'Resolved', 'Merged the two entries of the same customer.', 'Searched the mobile number
Found two entries
Selected Merge
Kept the entry with the GSTIN
Saved', '2026-11-16'),
('Customer master', 'SIM-090-1', 'vehicle owner change', 'vehicle owner change', 'Resolved', 'Transferred the vehicle to the new owner.', 'Opened the vehicle
Selected Change owner
Entered the new owner
Attached the papers
Saved', '2026-09-08'),
('Customer master', 'SIM-090-2', 'car sold to other person name not changed', 'car sold to other person name not changed', 'Closed', 'Transferred the vehicle to the new owner.', 'Opened the vehicle
Selected Change owner
Entered the new owner
Attached the papers
Saved', '2026-09-27'),
('Customer master', 'SIM-090-3', 'old owner name coming in job card', 'old owner name coming in job card', 'Resolved', 'Transferred the vehicle to the new owner.', 'Opened the vehicle
Selected Change owner
Entered the new owner
Attached the papers
Saved', '2026-10-16'),
('Customer master', 'SIM-090-4', 'ownership transfer in system', 'ownership transfer in system', 'Closed', 'Transferred the vehicle to the new owner.', 'Opened the vehicle
Selected Change owner
Entered the new owner
Attached the papers
Saved', '2026-11-04'),
('Customer master', 'SIM-090-5', 'new owner cannot be added to vehicle', 'new owner cannot be added to vehicle', 'Resolved', 'Transferred the vehicle to the new owner.', 'Opened the vehicle
Selected Change owner
Entered the new owner
Attached the papers
Saved', '2026-11-23'),
('Customer master', 'SIM-091-1', 'customer mobile number wrong', 'customer mobile number wrong', 'Resolved', 'Corrected the mobile number and confirmed it with a code.', 'Opened the customer
Entered the new mobile number
Sent the code
Entered the code
Saved', '2026-09-15'),
('Customer master', 'SIM-091-2', 'how to update phone number of customer', 'how to update phone number of customer', 'Closed', 'Corrected the mobile number and confirmed it with a code.', 'Opened the customer
Entered the new mobile number
Sent the code
Entered the code
Saved', '2026-10-04'),
('Customer master', 'SIM-091-3', 'mobile number change not saving', 'mobile number change not saving', 'Resolved', 'Corrected the mobile number and confirmed it with a code.', 'Opened the customer
Entered the new mobile number
Sent the code
Entered the code
Saved', '2026-10-23'),
('Customer master', 'SIM-091-4', 'customer contact details incorrect', 'customer contact details incorrect', 'Closed', 'Corrected the mobile number and confirmed it with a code.', 'Opened the customer
Entered the new mobile number
Sent the code
Entered the code
Saved', '2026-11-11'),
('Customer master', 'SIM-091-5', 'otp for number change not coming', 'otp for number change not coming', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-03'),
('Customer complaint', 'SIM-092-1', 'complaint not getting closed', 'complaint not getting closed', 'Resolved', 'Entered the cause and the solution, then closed the complaint.', 'Opened the complaint
Saw that the cause was empty
Entered cause and solution
Closed the complaint', '2026-09-22'),
('Customer complaint', 'SIM-092-2', 'customer complaint pending', 'customer complaint pending', 'Closed', 'Entered the cause and the solution, then closed the complaint.', 'Opened the complaint
Saw that the cause was empty
Entered cause and solution
Closed the complaint', '2026-10-11'),
('Customer complaint', 'SIM-092-3', 'complaint closing remarks mandatory', 'complaint closing remarks mandatory', 'Resolved', 'Entered the cause and the solution, then closed the complaint.', 'Opened the complaint
Saw that the cause was empty
Entered cause and solution
Closed the complaint', '2026-10-30'),
('Customer complaint', 'SIM-092-4', 'complaint status still open', 'complaint status still open', 'Closed', 'Entered the cause and the solution, then closed the complaint.', 'Opened the complaint
Saw that the cause was empty
Entered cause and solution
Closed the complaint', '2026-11-18'),
('Customer complaint', 'SIM-092-5', 'escalated complaint cannot close', 'escalated complaint cannot close', 'Resolved', 'Entered the cause and the solution, then closed the complaint.', 'Opened the complaint
Saw that the cause was empty
Entered cause and solution
Closed the complaint', '2026-09-10'),
('Day closing', 'SIM-093-1', 'day closing not happening', 'day closing not happening', 'Resolved', 'Posted the open receipt and closed the day.', 'Opened day closing
Read the message open receipts
Found one receipt in draft
Posted it
Closed the day', '2026-09-29'),
('Day closing', 'SIM-093-2', 'day end error open receipt', 'day end error open receipt', 'Closed', 'Posted the open receipt and closed the day.', 'Opened day closing
Read the message open receipts
Found one receipt in draft
Posted it
Closed the day', '2026-10-18'),
('Day closing', 'SIM-093-3', 'unable to close the day', 'unable to close the day', 'Resolved', 'Posted the open receipt and closed the day.', 'Opened day closing
Read the message open receipts
Found one receipt in draft
Posted it
Closed the day', '2026-11-06'),
('Day closing', 'SIM-093-4', 'day close pending from yesterday', 'day close pending from yesterday', 'Closed', 'Posted the open receipt and closed the day.', 'Opened day closing
Read the message open receipts
Found one receipt in draft
Posted it
Closed the day', '2026-11-25'),
('Day closing', 'SIM-093-5', 'cashier closing blocked by draft receipt', 'cashier closing blocked by draft receipt', 'Resolved', 'Posted the open receipt and closed the day.', 'Opened day closing
Read the message open receipts
Found one receipt in draft
Posted it
Closed the day', '2026-09-17'),
('Day closing', 'SIM-094-1', 'cash difference in day closing', 'cash difference in day closing', 'Resolved', 'Found the cash expense that was not entered and closed the day without a difference.', 'Opened day closing
Saw a difference in cash
Counted the cash
Found an expense that was not entered
Entered it
Closed the day', '2026-10-06'),
('Day closing', 'SIM-094-2', 'cash not matching with system', 'cash not matching with system', 'Closed', 'Found the cash expense that was not entered and closed the day without a difference.', 'Opened day closing
Saw a difference in cash
Counted the cash
Found an expense that was not entered
Entered it
Closed the day', '2026-10-25'),
('Day closing', 'SIM-094-3', 'counter cash short in day end', 'counter cash short in day end', 'Resolved', 'Found the cash expense that was not entered and closed the day without a difference.', 'Opened day closing
Saw a difference in cash
Counted the cash
Found an expense that was not entered
Entered it
Closed the day', '2026-11-13'),
('Day closing', 'SIM-094-4', 'excess cash showing at closing', 'excess cash showing at closing', 'Closed', 'Found the cash expense that was not entered and closed the day without a difference.', 'Opened day closing
Saw a difference in cash
Counted the cash
Found an expense that was not entered
Entered it
Closed the day', '2026-09-05'),
('Day closing', 'SIM-094-5', 'cash and report total different', 'cash and report total different', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-09-24'),
('Credit customer', 'SIM-095-1', 'credit limit exceeded for company', 'credit limit exceeded for company', 'Resolved', 'Asked the accounts team to raise the credit limit and made the invoice.', 'Opened the credit customer
Saw that the limit is used
Asked the accounts team
Saw the new limit
Made the invoice', '2026-10-13'),
('Credit customer', 'SIM-095-2', 'credit bill not possible limit over', 'credit invoice not possible limit over', 'Closed', 'Asked the accounts team to raise the credit limit and made the invoice.', 'Opened the credit customer
Saw that the limit is used
Asked the accounts team
Saw the new limit
Made the invoice', '2026-11-01'),
('Credit customer', 'SIM-095-3', 'fleet customer credit blocked', 'fleet customer credit blocked', 'Resolved', 'Asked the accounts team to raise the credit limit and made the invoice.', 'Opened the credit customer
Saw that the limit is used
Asked the accounts team
Saw the new limit
Made the invoice', '2026-11-20'),
('Credit customer', 'SIM-095-4', 'credit invoice not saving outstanding high', 'credit invoice not saving outstanding high', 'Closed', 'Asked the accounts team to raise the credit limit and made the invoice.', 'Opened the credit customer
Saw that the limit is used
Asked the accounts team
Saw the new limit
Made the invoice', '2026-09-12'),
('Credit customer', 'SIM-095-5', 'increase credit limit of customer', 'increase credit limit of customer', 'Resolved', 'Asked the accounts team to raise the credit limit and made the invoice.', 'Opened the credit customer
Saw that the limit is used
Asked the accounts team
Saw the new limit
Made the invoice', '2026-10-01'),
('Login / access', 'SIM-096-1', 'user id locked', 'user id locked', 'Resolved', 'Waited 15 minutes and then reset the password one time.', 'Saw that the user is locked
Waited 15 minutes
Selected Forgot password
Entered the new password
Logged in', '2026-10-20'),
('Login / access', 'SIM-096-2', 'login blocked after wrong password', 'login blocked after wrong password', 'Closed', 'Waited 15 minutes and then reset the password one time.', 'Saw that the user is locked
Waited 15 minutes
Selected Forgot password
Entered the new password
Logged in', '2026-11-08'),
('Login / access', 'SIM-096-3', 'account locked too many attempts', 'account locked too many attempts', 'Resolved', 'Waited 15 minutes and then reset the password one time.', 'Saw that the user is locked
Waited 15 minutes
Selected Forgot password
Entered the new password
Logged in', '2026-11-27'),
('Login / access', 'SIM-096-4', 'cannot login user is locked', 'cannot login user is locked', 'Closed', 'Waited 15 minutes and then reset the password one time.', 'Saw that the user is locked
Waited 15 minutes
Selected Forgot password
Entered the new password
Logged in', '2026-09-19'),
('Login / access', 'SIM-096-5', 'password wrong three times now blocked', 'password wrong three times now blocked', 'Resolved', 'Waited 15 minutes and then reset the password one time.', 'Saw that the user is locked
Waited 15 minutes
Selected Forgot password
Entered the new password
Logged in', '2026-10-08'),
('Login / access', 'SIM-097-1', 'password reset link not coming', 'password reset link not coming', 'Resolved', 'Corrected the email address of the user, so that the reset message arrived.', 'Opened the user
Saw the old email address
Corrected it
Sent the reset message again
The user set a new password', '2026-10-27'),
('Login / access', 'SIM-097-2', 'forgot password mail not received', 'forgot password mail not received', 'Closed', 'Corrected the email address of the user, so that the reset message arrived.', 'Opened the user
Saw the old email address
Corrected it
Sent the reset message again
The user set a new password', '2026-11-15'),
('Login / access', 'SIM-097-3', 'reset otp not coming on mobile', 'reset otp not coming on mobile', 'Resolved', 'Corrected the email address of the user, so that the reset message arrived.', 'Opened the user
Saw the old email address
Corrected it
Sent the reset message again
The user set a new password', '2026-09-07'),
('Login / access', 'SIM-097-4', 'password reset email going to old id', 'password reset email going to old id', 'Closed', 'Corrected the email address of the user, so that the reset message arrived.', 'Opened the user
Saw the old email address
Corrected it
Sent the reset message again
The user set a new password', '2026-09-26'),
('Login / access', 'SIM-097-5', 'unable to reset password no message', 'unable to reset password no message', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-10-15'),
('Login / access', 'SIM-098-1', 'user already logged in message', 'user already logged in message', 'Resolved', 'Ended the old session of the user and logged in again.', 'Saw the message already logged in
Opened active sessions
Ended the old session
Logged in again', '2026-11-03'),
('Login / access', 'SIM-098-2', 'session active on other computer', 'session active on other computer', 'Closed', 'Ended the old session of the user and logged in again.', 'Saw the message already logged in
Opened active sessions
Ended the old session
Logged in again', '2026-11-22'),
('Login / access', 'SIM-098-3', 'login not allowed already in use', 'login not allowed already in use', 'Resolved', 'Ended the old session of the user and logged in again.', 'Saw the message already logged in
Opened active sessions
Ended the old session
Logged in again', '2026-09-14'),
('Login / access', 'SIM-098-4', 'logout automatically again and again', 'logout automatically again and again', 'Closed', 'Ended the old session of the user and logged in again.', 'Saw the message already logged in
Opened active sessions
Ended the old session
Logged in again', '2026-10-03'),
('Login / access', 'SIM-098-5', 'session expired error every few minutes', 'session expired error every few minutes', 'Resolved', 'Ended the old session of the user and logged in again.', 'Saw the message already logged in
Opened active sessions
Ended the old session
Logged in again', '2026-10-22'),
('User role', 'SIM-099-1', 'menu not showing for new user', 'menu not showing for new user', 'Resolved', 'Gave the user the role service advisor, so that the menu was visible.', 'Opened the user
Saw that no role was assigned
Assigned the role service advisor
The user logged in again', '2026-11-10'),
('User role', 'SIM-099-2', 'job card menu missing after login', 'job card menu missing after login', 'Closed', 'Gave the user the role service advisor, so that the menu was visible.', 'Opened the user
Saw that no role was assigned
Assigned the role service advisor
The user logged in again', '2026-09-02'),
('User role', 'SIM-099-3', 'access denied error on screen', 'access denied error on screen', 'Resolved', 'Gave the user the role service advisor, so that the menu was visible.', 'Opened the user
Saw that no role was assigned
Assigned the role service advisor
The user logged in again', '2026-09-21'),
('User role', 'SIM-099-4', 'new employee has no rights', 'new employee has no rights', 'Closed', 'Gave the user the role service advisor, so that the menu was visible.', 'Opened the user
Saw that no role was assigned
Assigned the role service advisor
The user logged in again', '2026-10-10'),
('User role', 'SIM-099-5', 'screen not visible for advisor', 'screen not visible for advisor', 'Resolved', 'Gave the user the role service advisor, so that the menu was visible.', 'Opened the user
Saw that no role was assigned
Assigned the role service advisor
The user logged in again', '2026-10-29'),
('User role', 'SIM-100-1', 'user branch change', 'user branch change', 'Resolved', 'Moved the user to the new branch.', 'Opened the user
Saw the old branch
Selected the new branch
Saved
The user logged in again', '2026-11-17'),
('User role', 'SIM-100-2', 'transferred employee seeing old branch', 'transferred employee seeing old branch', 'Closed', 'Moved the user to the new branch.', 'Opened the user
Saw the old branch
Selected the new branch
Saved
The user logged in again', '2026-09-09'),
('User role', 'SIM-100-3', 'login opens wrong branch', 'login opens wrong branch', 'Resolved', 'Moved the user to the new branch.', 'Opened the user
Saw the old branch
Selected the new branch
Saved
The user logged in again', '2026-09-28'),
('User role', 'SIM-100-4', 'branch not available for user', 'branch not available for user', 'Closed', 'Moved the user to the new branch.', 'Opened the user
Saw the old branch
Selected the new branch
Saved
The user logged in again', '2026-10-17'),
('User role', 'SIM-100-5', 'need access to second branch', 'need access to second branch', 'Resolved', 'Issue is resolved hence closing ticket', NULL, '2026-11-05'),
('Reports', 'SIM-101-1', 'report not opening', 'report not opening', 'Resolved', 'Selected a shorter time and exported the report.', 'Opened the report
Saw that it does not finish
Selected one month instead of one year
Exported it to Excel', '2026-11-24'),
('Reports', 'SIM-101-2', 'report taking too much time', 'report taking too much time', 'Closed', 'Selected a shorter time and exported the report.', 'Opened the report
Saw that it does not finish
Selected one month instead of one year
Exported it to Excel', '2026-09-16'),
('Reports', 'SIM-101-3', 'excel export not working', 'excel export not working', 'Resolved', 'Selected a shorter time and exported the report.', 'Opened the report
Saw that it does not finish
Selected one month instead of one year
Exported it to Excel', '2026-10-05'),
('Reports', 'SIM-101-4', 'report download stuck', 'report download stuck', 'Closed', 'Selected a shorter time and exported the report.', 'Opened the report
Saw that it does not finish
Selected one month instead of one year
Exported it to Excel', '2026-10-24'),
('Reports', 'SIM-101-5', 'blank page when opening monthly report', 'blank page when opening monthly report', 'Resolved', 'Selected a shorter time and exported the report.', 'Opened the report
Saw that it does not finish
Selected one month instead of one year
Exported it to Excel', '2026-11-12');
DELETE FROM tickets WHERE ticket_no LIKE 'SIM-%';
INSERT INTO categories(name) SELECT DISTINCT type FROM practice ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no, category_id, title, clean_text, status, resolution_notes, steps, created_at, source)
SELECT p.ticket_no, c.id, p.title, p.clean_text, p.status, p.solution, p.steps, p.day, 'SYNTHETIC'
FROM practice p JOIN categories c ON lower(c.name) = lower(p.type);
