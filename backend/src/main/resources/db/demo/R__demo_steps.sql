-- Banavati incidents mein kya-kya kiya gaya. Asli (REAL) tickets ko kabhi nahi chhuta.
UPDATE tickets t SET steps = v.steps FROM (VALUES
('Corrected the customer mobile and sent the approval link again.', 'Opened the job card and checked the approval status
Found that the customer mobile number was wrong
Corrected the customer mobile and sent the approval link again
Checked again and it was working'),
('Refreshed the approval status from the job card.', 'Opened the job card
Found that the customer had approved, but the old status was still showing
Refreshed the approval status from the job card
Checked again and it was working'),
('Sent a new approval link to the customer.', 'Opened the approval history in the job card
Found that the old link had expired
Sent a new approval link to the customer
Checked again and it was working'),
('Took customer approval first, then added the work line.', 'Opened the job card
Found that the work line needs customer approval first
Took customer approval first
Added the work line
Checked again and it was working'),
('Accounts approved the refund request.', 'Opened the refund list
Found that the request was waiting for accounts
Accounts approved the refund request
Checked again and it was working'),
('Accounts moved the advance to the correct customer.', 'Opened the advance receipt
Found that it was made for another customer
Accounts moved the advance to the correct customer
Checked again and it was working'),
('Selected the advance receipt on the payment tab.', 'Opened the invoice and went to the payment tab
Found that the advance receipt was not selected
Selected the advance receipt on the payment tab
Checked again and it was working'),
('Activated the package after posting its payment.', 'Opened the customer package screen
Found that the package payment was not posted
Activated the package after posting its payment
Checked again and it was working'),
('Entered the present km reading and renewed again.', 'Opened the package renewal screen
Found that the present km reading was empty
Entered the present km reading and renewed again
Checked again and it was working'),
('Moved the package to the correct vehicle after manager approval.', 'Opened the package details
Found that it was linked to another vehicle of the same customer
Moved the package to the correct vehicle after manager approval
Checked again and it was working'),
('Reversed the extra package use from the cancelled job card.', 'Opened the package usage list
Found that a cancelled job card had also used the package
Reversed the extra package use from the cancelled job card
Checked again and it was working'),
('Cancelled the old booking and made a new one.', 'Opened the booking
Found that the old booking was already confirmed, so the date was locked
Cancelled the old booking and made a new one
Checked again and it was working'),
('Moved one booking to the next free slot.', 'Opened the calendar for that day
Found that two bookings had the same slot
Moved one booking to the next free slot
Checked again and it was working'),
('Opened the slot from the workshop capacity screen.', 'Opened the workshop capacity screen
Found that the slot was closed for that day
Opened the slot from the workshop capacity screen
Checked again and it was working'),
('Selected the correct branch in the calendar.', 'Opened the appointment calendar
Found that another branch was selected
Selected the correct branch in the calendar
Checked again and it was working'),
('Added the paint material from the material tab, not from parts.', 'Opened the body repair job card
Found that paint material was being searched in the parts tab
Added the paint material from the material tab, not from parts
Checked again and it was working'),
('Closed the old vehicle in that bay.', 'Opened the bay screen
Found that an old vehicle was still showing in the bay
Closed the old vehicle in that bay
Checked again and it was working'),
('Completed the denting stage first, then moved to paint.', 'Opened the body repair stages
Found that the denting stage was still open
Completed the denting stage first
Moved to paint
Checked again and it was working'),
('Corrected the panel selection on the damage sketch.', 'Opened the painting estimate
Found that one extra panel was selected
Corrected the panel selection on the damage sketch
Checked again and it was working'),
('Selected body repair as the job type.', 'Opened the job card
Found that the job type was general service
Selected body repair as the job type
Checked again and it was working'),
('Added the towing charge line from the breakdown request.', 'Opened the invoice and the breakdown request
Found that the towing charge was not added
Added the towing charge line from the breakdown request
Checked again and it was working'),
('Driver logged in again on the mobile app.', 'Opened the towing screen
Found that the driver was logged out of the mobile app
Driver logged in again on the mobile app
Checked again and it was working'),
('Entered the breakdown place and saved again.', 'Opened the breakdown call
Found that the breakdown place was empty
Entered the breakdown place and saved again
Checked again and it was working'),
('Opened the request again from the closed list.', 'Opened the closed request list
Found that the request was closed by mistake
Opened the request again from the closed list
Checked again and it was working'),
('Selected a free towing vehicle and assigned the driver.', 'Opened the towing request
Found that the selected towing vehicle was busy
Selected a free towing vehicle and assigned the driver
Checked again and it was working'),
('Accounts increased the credit limit after approval.', 'Opened the customer account
Found that the credit limit was fully used
Accounts increased the credit limit after approval
Checked again and it was working'),
('Marked the customer as a credit customer.', 'Opened the customer master
Found that the customer was marked as cash only
Marked the customer as a credit customer
Checked again and it was working'),
('Matched the unadjusted receipts with the old bills.', 'Opened the customer account statement
Found that some receipts were not matched with any bill
Matched the unadjusted receipts with the old bills
Checked again and it was working'),
('Selected the correct account and month.', 'Opened the statement screen
Found that the wrong month was selected
Selected the correct account and month
Checked again and it was working'),
('Made a credit note in place of cancelling the invoice.', 'Opened the invoice
Found that a posted invoice cannot be cancelled
Made a credit note in place of cancelling the invoice
Checked again and it was working'),
('Made a credit note, then a new invoice for the correct customer.', 'Opened the wrong invoice
Found that it was posted for another customer
Made a credit note
Made a new invoice for the correct customer
Checked again and it was working'),
('Selected all the lines of the original invoice.', 'Opened the credit note
Found that one line of the invoice was not selected
Selected all the lines of the original invoice
Checked again and it was working'),
('Selected the reason and the original invoice.', 'Opened the credit note screen
Found that the reason and the original invoice were empty
Selected the reason and the original invoice
Checked again and it was working'),
('Corrected the manager email in the setup.', 'Opened the escalation setup
Found that the manager email was wrong
Corrected the manager email in the setup
Checked again and it was working'),
('Opened the complaint again and called the customer.', 'Opened the closed complaint
Found that there was no customer confirmation
Opened the complaint again and called the customer
Checked again and it was working'),
('Selected the call result and saved again.', 'Opened the feedback call entry
Found that the call result was empty
Selected the call result and saved again
Checked again and it was working'),
('Selected the complaint type and saved again.', 'Opened the complaint form
Found that the complaint type was empty
Selected the complaint type and saved again
Checked again and it was working'),
('Set the responsible manager for the branch.', 'Opened the branch setup
Found that no manager was set for complaints
Set the responsible manager for the branch
Checked again and it was working'),
('Merged the two customer records.', 'Opened the customer search
Found that the same customer was saved two times
Merged the two customer records
Checked again and it was working'),
('Corrected the mobile number of the customer.', 'Opened the customer details
Found that the mobile number had a wrong digit
Corrected the mobile number of the customer
Checked again and it was working'),
('Closed the previous day first.', 'Opened the day closing screen
Found that the previous day was still open
Closed the previous day first
Checked again and it was working'),
('Corrected the payment mode of one receipt.', 'Opened the cash report and counted the cash
Found that one card receipt was saved as cash
Corrected the payment mode of one receipt
Checked again and it was working'),
('Matched the machine batch report with the receipts.', 'Opened the card settlement screen
Found that one card payment was not in the receipts
Matched the machine batch report with the receipts
Checked again and it was working'),
('Posted the open receipts, then closed the day.', 'Opened the day closing screen
Found that some receipts were not posted
Posted the open receipts
Closed the day
Checked again and it was working'),
('Refreshed the online payment status.', 'Opened the day end report
Found that the online payment was still showing pending
Refreshed the online payment status
Checked again and it was working'),
('Got the discount approved, then opened the bill again.', 'Opened the bill
Found that the discount was waiting for approval
Got the discount approved
Opened the bill again
Checked again and it was working'),
('Removed the duplicate labour line, then saved the estimate again.', 'Opened the estimate
Found that the same labour line was added two times
Removed the duplicate labour line
Saved the estimate again
Checked again and it was working'),
('Assigned both technicians, then started the timer.', 'Opened the express bay screen
Found that only one technician was assigned
Assigned both technicians
Started the timer
Checked again and it was working'),
('Released the bay from the earlier vehicle.', 'Opened the express bay screen
Found that the earlier vehicle was still in the bay
Released the bay from the earlier vehicle
Checked again and it was working'),
('Selected a service type that is allowed in the express bay.', 'Opened the job card
Found that the service type is not allowed in the express bay
Selected a service type that is allowed in the express bay
Checked again and it was working'),
('Turned on the alert in the bay setup.', 'Opened the bay setup
Found that the time alert was off
Turned on the alert in the bay setup
Checked again and it was working'),
('Cancelled the wrong job card, then the coupon was free again.', 'Opened the coupon history
Found that a wrong job card had used the coupon
Cancelled the wrong job card
The coupon was free again
Checked again and it was working'),
('Entered the sale date of the vehicle and applied the coupon again.', 'Opened the vehicle details
Found that the sale date was empty
Entered the sale date of the vehicle and applied the coupon again
Checked again and it was working'),
('Filled the battery and tyre check points.', 'Opened the delivery inspection checklist
Found that the battery and tyre points were empty
Filled the battery and tyre check points
Checked again and it was working'),
('Selected the free service type in the job card.', 'Opened the job card
Found that paid service was selected
Selected the free service type in the job card
Checked again and it was working'),
('Adjusted the advance in the invoice, then made the gate pass.', 'Opened the invoice
Found that a small balance was showing because the advance was not adjusted
Adjusted the advance in the invoice
Made the gate pass
Checked again and it was working'),
('Manager cancelled the old pass and made a new one.', 'Opened the gate pass list
Found that the old pass was already marked as used
Manager cancelled the old pass and made a new one
Checked again and it was working'),
('Posted the receipt against the invoice, then made the gate pass.', 'Opened the invoice payment details
Found that the receipt was saved but not posted
Posted the receipt against the invoice
Made the gate pass
Checked again and it was working'),
('Selected the correct delivery gate and sent the pass again.', 'Opened the gate pass
Found that another delivery gate was selected
Selected the correct delivery gate and sent the pass again
Checked again and it was working'),
('Entered the missing HSN code and saved the item.', 'Opened the item in the master
Found that the HSN code was empty
Entered the missing HSN code and saved the item
Checked again and it was working'),
('Selected the correct branch.', 'Opened the search screen
Found that another branch was selected
Selected the correct branch
Checked again and it was working'),
('Selected the correct branch and searched again.', 'Opened the search screen
Found that another branch was selected
Selected the correct branch and searched again
Checked again and it was working'),
('Entered the customer share and the insurance share.', 'Opened the insurance invoice
Found that the two shares were empty
Entered the customer share and the insurance share
Checked again and it was working'),
('Selected a tie-up insurance company for the policy.', 'Opened the policy details
Found that the selected company has no cashless tie-up
Selected a tie-up insurance company for the policy
Checked again and it was working'),
('Selected the correct insurance company and saved again.', 'Opened the insurance claim
Found that the wrong insurance company was selected
Selected the correct insurance company and saved again
Checked again and it was working'),
('Updated the new policy dates from the renewed policy.', 'Opened the policy details
Found that the old policy dates were still saved
Updated the new policy dates from the renewed policy
Checked again and it was working'),
('Uploaded the survey report, then the status changed.', 'Opened the insurance claim
Found that the survey report was not uploaded
Uploaded the survey report
The status changed
Checked again and it was working'),
('Corrected the customer GSTIN, then generated the IRN again.', 'Opened the invoice and read the e-invoice error
Found that the customer GSTIN was wrong
Corrected the customer GSTIN
Generated the IRN again
Checked again and it was working'),
('Filled the missing customer address, then generated the IRN again.', 'Opened the invoice and read the e-invoice error
Found that the customer address was empty
Filled the missing customer address
Generated the IRN again
Checked again and it was working'),
('Closed the open labour line, then closed the job card.', 'Opened the job card labour list
Found that one labour line was still open
Closed the open labour line
Closed the job card
Checked again and it was working'),
('Completed the open labour line, then closed the job card.', 'Opened the job card labour list
Found that one labour line was not completed
Completed the open labour line
Closed the job card
Checked again and it was working'),
('Made the final invoice first, then closed the job card.', 'Opened the job card
Found that the final invoice was not made
Made the final invoice first
Closed the job card
Checked again and it was working'),
('Returned the unused part, then closed the job card.', 'Opened the job card parts list
Found that one issued part was not used
Returned the unused part
Closed the job card
Checked again and it was working'),
('Corrected the user ID.', 'Opened the login screen
Found that the user ID had a typing mistake
Corrected the user ID
Checked again and it was working'),
('Typed the correct user ID with Caps Lock off.', 'Opened the login screen
Found that Caps Lock was on
Typed the correct user ID with Caps Lock off
Checked again and it was working'),
('Waited 15 minutes, then used "Forgot password" one time.', 'Opened the login screen
Found that the account was locked after many wrong tries
Waited 15 minutes
Used "Forgot password" one time
Checked again and it was working'),
('Closed the outside work order, then added the vendor bill.', 'Opened the outside work order
Found that the work order was still open
Closed the outside work order
Added the vendor bill
Checked again and it was working'),
('Corrected the vendor bill amount and added it again.', 'Opened the vendor bill
Found that the amount was typed wrong
Corrected the vendor bill amount and added it again
Checked again and it was working'),
('Did the inward entry against the outside work order.', 'Opened the outside work order
Found that the inward entry was not done
Did the inward entry against the outside work order
Checked again and it was working'),
('Made the vendor active for this branch.', 'Opened the vendor master
Found that the vendor was not active for this branch
Made the vendor active for this branch
Checked again and it was working'),
('Work manager approved the amount above the limit.', 'Opened the outside work order
Found that the amount was above the approval limit
Work manager approved the amount above the limit
Checked again and it was working'),
('Approved the part request, then issued the part.', 'Opened the part request list
Found that the request was not approved
Approved the part request
Issued the part
Checked again and it was working'),
('Changed the unit from can to litre and issued again.', 'Opened the part request
Found that the unit was can, but the stock is kept in litre
Changed the unit from can to litre and issued again
Checked again and it was working'),
('Refreshed the job card after the store confirmed the issue.', 'Opened the job card parts list
Found that the store had not confirmed the issue
Refreshed the job card after the store confirmed the issue
Checked again and it was working'),
('Sent the part request again from the job card.', 'Opened the job card
Found that the first request was not sent
Sent the part request again from the job card
Checked again and it was working'),
('Did the goods receipt against the purchase order.', 'Opened the purchase order
Found that the goods receipt was not done
Did the goods receipt against the purchase order
Checked again and it was working'),
('Entered the received quantity and raised a shortage claim.', 'Opened the goods receipt
Found that the received quantity was less than the bill
Entered the received quantity and raised a shortage claim
Checked again and it was working'),
('Filled the order type and submitted again.', 'Opened the parts order
Found that the order type was empty
Filled the order type and submitted again
Checked again and it was working'),
('Parts manager approved the order.', 'Opened the purchase order
Found that it was waiting for the parts manager
Parts manager approved the order
Checked again and it was working'),
('Refreshed the order status from the supplier.', 'Opened the back order list
Found that the supplier status was old
Refreshed the order status from the supplier
Checked again and it was working'),
('Followed up the return note number with the supplier.', 'Opened the supplier return note
Found that the supplier had not sent the credit
Followed up the return note number with the supplier
Checked again and it was working'),
('Made the return within the same goods receipt.', 'Opened the goods receipt
Found that the return must be made from the same receipt
Made the return within the same goods receipt
Checked again and it was working'),
('Opened the counter bill and used the return option.', 'Opened the counter sale list
Found that the return option is only inside the original bill
Opened the counter bill and used the return option
Checked again and it was working'),
('Selected the original purchase bill, then saved the return.', 'Opened the supplier return
Found that the original purchase bill was not selected
Selected the original purchase bill
Saved the return
Checked again and it was working'),
('Technician returned the part first, then the store accepted it.', 'Opened the job card parts list
Found that the technician had not returned the part in the system
Technician returned the part first
The store accepted it
Checked again and it was working'),
('Posted the pending part receipt.', 'Opened the part stock and the goods receipt list
Found that the part receipt was not posted
Posted the pending part receipt
Checked again and it was working'),
('Selected the correct store location.', 'Opened the part search
Found that another store location was selected
Selected the correct store location
Checked again and it was working'),
('Selected the correct printer and printed again.', 'Opened the receipt from the receipt list
Found that another printer was selected
Selected the correct printer and printed again
Checked again and it was working'),
('Switched the printer on and used Reprint.', 'Opened the receipt list and checked the printer
Found that the printer was off
Switched the printer on and used Reprint
Checked again and it was working'),
('Used Reprint from the receipt list.', 'Opened the receipt list
Found that the receipt was saved, only the print was missed
Used Reprint from the receipt list
Checked again and it was working'),
('Completed the technician work first, then opened the checklist.', 'Opened the job card
Found that the technician work was still running
Completed the technician work first
Opened the checklist
Checked again and it was working'),
('Entered the test drive km out and km in.', 'Opened the road test entry
Found that the km out and km in were empty
Entered the test drive km out and km in
Checked again and it was working'),
('Filled all the checklist points and saved again.', 'Opened the final inspection checklist
Found that two points were empty
Filled all the checklist points and saved again
Checked again and it was working'),
('Inspector marked the failed point and sent it back to the workshop.', 'Opened the inspection result
Found that the failed point was not marked
Inspector marked the failed point and sent it back to the workshop
Checked again and it was working'),
('Inspector signed the checklist, then the status moved.', 'Opened the quality checklist
Found that the inspector sign was missing
Inspector signed the checklist
The status moved
Checked again and it was working'),
('Closed the campaign job card, then the status changed.', 'Opened the campaign job card
Found that the job card was still open
Closed the campaign job card
The status changed
Checked again and it was working'),
('Raised a campaign part order.', 'Opened the campaign part list
Found that the part was not in stock
Raised a campaign part order
Checked again and it was working'),
('Refreshed the campaign list with the full chassis number.', 'Opened the campaign screen
Found that only a part of the chassis number was typed
Refreshed the campaign list with the full chassis number
Checked again and it was working'),
('Selected the campaign code, then the amount became zero.', 'Opened the job card
Found that the campaign code was not selected
Selected the campaign code
The amount became zero
Checked again and it was working'),
('Entered the old job card number in the repeat repair field.', 'Opened the new job card
Found that the old job card number was empty
Entered the old job card number in the repeat repair field
Checked again and it was working'),
('Manager approved the no charge repair.', 'Opened the repeat repair job card
Found that it was waiting for the manager approval
Manager approved the no charge repair
Checked again and it was working'),
('Searched with the vehicle number in place of the job number.', 'Opened the job card search
Found that the old job number was typed wrong
Searched with the vehicle number in place of the job number
Checked again and it was working'),
('Selected the correct date range and downloaded again.', 'Opened the report screen
Found that the date range was wrong
Selected the correct date range and downloaded again
Checked again and it was working'),
('Added the missing next service date.', 'Opened the reminder list
Found that the next service date was empty
Added the missing next service date
Checked again and it was working'),
('Closed the old reminder manually.', 'Opened the reminder list
Found that the old reminder was still open
Closed the old reminder manually
Checked again and it was working'),
('Corrected the service type in the last job card.', 'Opened the last job card
Found that the wrong service type was selected
Corrected the service type in the last job card
Checked again and it was working'),
('Entered the km reading, then the next date was calculated.', 'Opened the last job card
Found that the km reading was empty
Entered the km reading
The next date was calculated
Checked again and it was working'),
('Selected the correct date range and branch.', 'Opened the reminder call list
Found that the wrong date range was selected
Selected the correct date range and branch
Checked again and it was working'),
('Corrected the bin in the part master.', 'Opened the part master
Found that the bin was an old one
Corrected the bin in the part master
Checked again and it was working'),
('Finished the open count sheet, then sales started.', 'Opened the stock count screen
Found that one count sheet was still open
Finished the open count sheet
Sales started
Checked again and it was working'),
('Parts manager approved the difference.', 'Opened the stock adjustment
Found that it was waiting for the parts manager
Parts manager approved the difference
Checked again and it was working'),
('Recounted the bin and posted the difference after approval.', 'Opened the stock count sheet
Found that the first count was wrong
Recounted the bin and posted the difference after approval
Checked again and it was working'),
('Selected the bin range and printed again.', 'Opened the count sheet screen
Found that the bin range was empty
Selected the bin range and printed again
Checked again and it was working'),
('Posted the pending transfer from the sending branch.', 'Opened the transfer list
Found that the sending branch had not posted the transfer
Posted the pending transfer from the sending branch
Checked again and it was working'),
('Posted the transfer issue at the sending branch.', 'Opened the transfer request
Found that the transfer issue was not posted
Posted the transfer issue at the sending branch
Checked again and it was working'),
('Receiving branch accepted the transfer from the in-transit list.', 'Opened the in-transit list
Found that the transfer was waiting to be accepted
Receiving branch accepted the transfer from the in-transit list
Checked again and it was working'),
('Sending branch manager approved the request.', 'Opened the transfer request
Found that it was waiting for the sending branch manager
Sending branch manager approved the request
Checked again and it was working'),
('Marked the technician present in the shift screen.', 'Opened the shift screen
Found that the technician was marked absent
Marked the technician present in the shift screen
Checked again and it was working'),
('Stopped the earlier running clock, then started the new work.', 'Opened the technician time sheet
Found that an earlier clock was still running
Stopped the earlier running clock
Started the new work
Checked again and it was working'),
('Supervisor corrected the clock time in the time sheet.', 'Opened the technician time sheet
Found that the clock was stopped late
Supervisor corrected the clock time in the time sheet
Checked again and it was working'),
('Supervisor stopped the old clock from the time sheet.', 'Opened the technician time sheet
Found that the clock was not stopped the day before
Supervisor stopped the old clock from the time sheet
Checked again and it was working'),
('Added the approval right to the role.', 'Opened the role setup
Found that the role had no approval right
Added the approval right to the role
Checked again and it was working'),
('Added the correct role for the new staff.', 'Opened the user in the user list
Found that no role was given
Added the correct role for the new staff
Checked again and it was working'),
('Added the second branch to the user.', 'Opened the user in the user list
Found that only one branch was given
Added the second branch to the user
Checked again and it was working'),
('Made the user inactive.', 'Opened the user list
Found that the user was still active
Made the user inactive
Checked again and it was working'),
('Entered a km reading higher than the last visit.', 'Opened the vehicle check-in and the last visit
Found that the new reading was lower than the last visit
Entered a km reading higher than the last visit
Checked again and it was working'),
('Entered the km reading and saved again.', 'Opened the vehicle check-in
Found that the km reading was empty
Entered the km reading and saved again
Checked again and it was working'),
('Reduced the photo size and uploaded again.', 'Opened the vehicle check-in
Found that the photo was too big
Reduced the photo size and uploaded again
Checked again and it was working'),
('Refreshed the check-in screen and opened the checklist again.', 'Opened the vehicle check-in
Found that the checklist had not loaded
Refreshed the check-in screen and opened the checklist again
Checked again and it was working'),
('Added the failure code and photo, then submitted again.', 'Opened the warranty claim
Found that the failure code and photo were missing
Added the failure code and photo
Submitted again
Checked again and it was working'),
('Attached the failed part photo and sent the claim again.', 'Opened the rejected warranty claim and read the reason
Found that the failed part photo was missing
Attached the failed part photo and sent the claim again
Checked again and it was working'),
('Corrected the sale date of the vehicle.', 'Opened the vehicle details
Found that the sale date was wrong
Corrected the sale date of the vehicle
Checked again and it was working'),
('Made the return note for the failed part.', 'Opened the warranty claim
Found that the return note was not made
Made the return note for the failed part
Checked again and it was working'),
('Marked the part as warranty in the job card.', 'Opened the job card parts list
Found that the part was marked as customer paid
Marked the part as warranty in the job card
Checked again and it was working')
) AS v(solution, steps) WHERE t.resolution_notes = v.solution AND t.source = 'SYNTHETIC' AND t.steps IS NULL;
