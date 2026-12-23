-- Banavati demo data. Koi asli ticket ya company ka data nahi hai.
DO $demo$
DECLARE f BIGINT;
BEGIN
IF EXISTS (SELECT 1 FROM fixes WHERE created_by = 'demo') THEN RETURN; END IF;
INSERT INTO categories(name) VALUES ('IRN / e-invoice');
INSERT INTO categories(name) VALUES ('Payment / receipt');
INSERT INTO categories(name) VALUES ('Job card');
INSERT INTO categories(name) VALUES ('Parts / stock');
INSERT INTO categories(name) VALUES ('Login / access');
INSERT INTO categories(name) VALUES ('General error');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('BIL-01','Create invoice','Billing > Invoice > Create');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('BIL-02','Print invoice','Billing > Invoice > Print');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('PAY-01','Payment screen','Billing > Payment');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('PAY-02','Receipt list','Billing > Receipt list');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('JOB-01','Job card','Service > Job card');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('BIL-03','Final invoice','Billing > Final invoice');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('PRT-01','Parts search','Parts > Search');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('SYS-01','Login','Login');
INSERT INTO screens(screen_code,name,menu_path) VALUES ('MST-01','Tax code','Master > Tax code');
INSERT INTO glossary(word,meaning) VALUES ('bill','invoice');
INSERT INTO glossary(word,meaning) VALUES ('nil','zero');
INSERT INTO glossary(word,meaning) VALUES ('einvoice','e-invoice');
INSERT INTO glossary(word,meaning) VALUES ('jobcard','job card');
INSERT INTO glossary(word,meaning) VALUES ('pwd','password');
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-101',id,'IRN not generated','irn not generated','Resolved','Corrected the customer GSTIN, then generated the IRN again.','2026-11-03','SYNTHETIC' FROM categories WHERE name='IRN / e-invoice';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-108',id,'IRN not generated for new invoice','irn not generated for new invoice','Closed','Corrected the customer GSTIN, then generated the IRN again.','2026-11-07','SYNTHETIC' FROM categories WHERE name='IRN / e-invoice';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-114',id,'IRN error on save','irn error on save','Closed','Filled the missing customer address, then generated the IRN again.','2026-11-12','SYNTHETIC' FROM categories WHERE name='IRN / e-invoice';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-119',id,'e-invoice pending, no IRN','e-invoice pending, no irn','Resolved',NULL,'2026-11-18','SYNTHETIC' FROM categories WHERE name='IRN / e-invoice';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-102',id,'Receipt not printing','receipt not printing','Closed','Selected the correct printer and printed again.','2026-11-05','SYNTHETIC' FROM categories WHERE name='Payment / receipt';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-111',id,'Payment receipt print blank','payment receipt print blank','Resolved','Used Reprint from the receipt list.','2026-11-10','SYNTHETIC' FROM categories WHERE name='Payment / receipt';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-121',id,'Receipt printing on wrong printer','receipt printing on wrong printer','Closed','Selected the correct printer and printed again.','2026-11-20','SYNTHETIC' FROM categories WHERE name='Payment / receipt';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-103',id,'Job card not closing','job card not closing','Resolved','Completed the open labour line, then closed the job card.','2026-11-09','SYNTHETIC' FROM categories WHERE name='Job card';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-112',id,'Unable to close job card','unable to close job card','Closed','Completed the open labour line, then closed the job card.','2026-11-11','SYNTHETIC' FROM categories WHERE name='Job card';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-124',id,'Job card close button not working','job card close button not working','Closed','Made the final invoice first, then closed the job card.','2026-11-23','SYNTHETIC' FROM categories WHERE name='Job card';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-104',id,'Part stock showing zero','part stock showing zero','Closed','Posted the pending part receipt.','2026-11-12','SYNTHETIC' FROM categories WHERE name='Parts / stock';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-116',id,'Stock mismatch after part receipt','stock mismatch after part receipt','Resolved','Posted the pending part receipt.','2026-11-15','SYNTHETIC' FROM categories WHERE name='Parts / stock';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-126',id,'Part not showing in stock','part not showing in stock','Closed','Selected the correct store location.','2026-11-25','SYNTHETIC' FROM categories WHERE name='Parts / stock';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-106',id,'Password reset not working','password reset not working','Resolved','Waited 15 minutes, then used "Forgot password" one time.','2026-11-14','SYNTHETIC' FROM categories WHERE name='Login / access';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-117',id,'User login locked','user login locked','Closed','Waited 15 minutes, then used "Forgot password" one time.','2026-11-17','SYNTHETIC' FROM categories WHERE name='Login / access';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-128',id,'Unable to login after password change','unable to login after password change','Closed','Corrected the user ID.','2026-11-27','SYNTHETIC' FROM categories WHERE name='Login / access';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-107',id,'Record not found in tax code','record not found in tax code','Resolved','Entered the missing HSN code and saved the item.','2026-11-16','SYNTHETIC' FROM categories WHERE name='General error';
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-122',id,'Record not found on job card','record not found on job card','Closed','Selected the correct branch.','2026-11-21','SYNTHETIC' FROM categories WHERE name='General error';
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'IRN not generated',ARRAY['irn not generated','irn error','e-invoice not created','irn not generated for customer invoice']::text[],ARRAY['irn not generated','irn not generated','irn error','e-invoice not created','irn not generated for customer invoice']::text[],'Invoice no., e-invoice status screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='IRN / e-invoice' AND s.name='Create invoice' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Open the invoice and check the e-invoice status.','What does it show?','The e-invoice status tells if the invoice was sent to the GST portal. "Processed" means the portal has replied. "Not processed" means it has not.','[{"label":"Processed","next":"4"},{"label":"Not processed","next":"2"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Open the customer details and check the GSTIN and address.','Is the GSTIN 15 characters long?','The GST portal rejects the invoice if the GSTIN is wrong or the address is empty. Count the characters. It must be exactly 15.','[{"label":"Yes, it is correct","next":"3"},{"label":"No, I corrected it","next":"3"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,3,'Go back to the invoice and generate the IRN one time only.','Did it work?','Please press the button only once and wait. Pressing again and again can create duplicate requests.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,4,'Close the invoice and open it again.','Can you see the IRN now?','The IRN is already created. Sometimes the screen shows old data until you open it again.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'IRN not generated',ARRAY['irn not generated','irn error','e-invoice not created','irn not generated for customer invoice']::text[],ARRAY['irn not generated','irn not generated','irn error','e-invoice not created','irn not generated for customer invoice']::text[],'Invoice no., e-invoice status screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='IRN / e-invoice' AND s.name='Print invoice' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Open the invoice on screen and look for the IRN number.','Is the IRN number there?','First we check if the IRN is missing, or only the print is missing it.','[{"label":"Yes, it is there","next":"2"},{"label":"No IRN number","next":"FAIL"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Close the old print preview and print the invoice again.','Does the print show the IRN now?','An old preview keeps the old copy. A new preview takes the latest invoice.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Receipt not printing',ARRAY['receipt not printing','receipt print not coming','payment receipt not printed']::text[],ARRAY['receipt not printing','receipt not printing','receipt print not coming','payment receipt not printed']::text[],'Receipt no., error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='Payment / receipt' AND s.name='Payment screen' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check that the printer is switched on and connected.','Is it on?','Look for a green light on the printer. Also check that paper is there.','[{"label":"Yes, it is on","next":"2"},{"label":"No, I switched it on","next":"2"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Select the correct printer in the print window and print one receipt.','Did it print?','The system may be sending the print to another printer. The printer name is shown at the top of the print window.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Receipt not printing',ARRAY['receipt not printing','receipt print not coming','payment receipt not printed']::text[],ARRAY['receipt not printing','receipt not printing','receipt print not coming','payment receipt not printed']::text[],'Receipt no., error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='Payment / receipt' AND s.name='Receipt list' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Open the receipt from the list and select Reprint.','Did it print?','Reprint makes a copy of the same receipt. It does not make a new payment.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Job card not closing',ARRAY['job card not closing','unable to close job card','job card not getting close','job order close error']::text[],ARRAY['job card not closing','job card not closing','unable to close job card','job card not getting close','job order close error']::text[],'Job card no., error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='Job card' AND s.name='Job card' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check that every labour line and part line is completed.','Is any line still open?','A job card cannot close if even one line is open. Open lines normally show a different status.','[{"label":"Yes, a line is open","next":"2"},{"label":"No, all completed","next":"3"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Complete the open line and save the job card.','Is it saved?','If the work was not done, ask your supervisor before removing the line.','[{"label":"Yes, saved","next":"3"},{"label":"Not saving","next":"FAIL"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,3,'Close the job card again.','Did it work?','Wait for the screen to finish loading before you press Close.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Job card not closing',ARRAY['job card not closing','unable to close job card','job card not getting close','job order close error']::text[],ARRAY['job card not closing','job card not closing','unable to close job card','job card not getting close','job order close error']::text[],'Job card no., error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='Job card' AND s.name='Final invoice' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check that the final invoice is made for this job card.','Is the invoice there?','The job card normally closes only after the final invoice.','[{"label":"Yes, it is there","next":"FAIL"},{"label":"No, I made it now","next":"2"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Go back to the job card and close it.','Did it work?','Open the job card again so that it takes the new invoice.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Part stock showing zero',ARRAY['part stock showing zero','stock showing zero but part is there','part not available in stock','stock mismatch']::text[],ARRAY['part stock showing zero','part stock showing zero','stock showing zero but part is there','part not available in stock','stock mismatch']::text[],'Part no., location, physical count','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='Parts / stock' AND s.name='Parts search' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check that the correct branch and store location are selected.','Were they correct?','Stock is counted for each location. If another location is selected, it can show zero.','[{"label":"Yes, correct","next":"2"},{"label":"No, I changed it","next":"3"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Open the part receipt and check if it is posted.','Is it posted?','A part is added to stock only after its receipt is posted.','[{"label":"Yes, posted","next":"FAIL"},{"label":"No, I posted it now","next":"3"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,3,'Search the part again.','Is the stock correct now?','Type the full part number, without spaces.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Password reset fails',ARRAY['password reset not working','password reset fails','login locked','unable to login','user id locked']::text[],ARRAY['password reset fails','password reset not working','password reset fails','login locked','unable to login','user id locked']::text[],'User ID (never your password), error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='Login / access' AND s.name='Login' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check the user ID, and check that Caps Lock is off.','Can you log in now?','Please never share your password in this chat.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"2"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Wait 15 minutes and use "Forgot password" one time.','Did it work?','After many wrong tries the user can get locked for some time.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Record not found',ARRAY['record not found','no record found','data not found error']::text[],ARRAY['record not found','record not found','no record found','data not found error']::text[],'Screen name, record no., error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='General error' AND s.name='Tax code' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check that the HSN code is entered for this item.','Is it entered?','The tax code is searched by using the HSN code. If the HSN code is empty, nothing is found.','[{"label":"Yes, entered","next":"2"},{"label":"No, I entered it","next":"2"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Save the item and open the tax code screen again.','Is the error gone?','The new HSN code is used only after you save the item.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
INSERT INTO fixes(category_id,screen_id,problem,phrases,search_phrases,checklist,status,created_by,approved_by,approved_at) SELECT c.id,s.id,'Record not found',ARRAY['record not found','no record found','data not found error']::text[],ARRAY['record not found','record not found','no record found','data not found error']::text[],'Screen name, record no., error screenshot','APPROVED','demo','demo',now() FROM categories c, screens s WHERE c.name='General error' AND s.name='Job card' RETURNING id INTO f;
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,1,'Check the job card number and the branch.','Were they correct?','A job card of another branch may not open in your branch.','[{"label":"Yes, correct","next":"FAIL"},{"label":"No, I corrected it","next":"2"}]');
INSERT INTO fix_steps(fix_id,step_no,instruction,question,explanation,options) VALUES (f,2,'Search the job card again.','Is the error gone?','Type only the number, without spaces.','[{"label":"Yes, it worked","next":"DONE"},{"label":"No, still same","next":"FAIL"}]');
END $demo$;
UPDATE fixes SET likely_cause = 'The tax portal did not accept the invoice, or its reply has not reached our screen yet.' WHERE created_by = 'demo' AND likely_cause IS NULL AND problem = 'IRN not generated';
UPDATE fixes SET likely_cause = 'The print went to another printer, or the printer is off or not connected.' WHERE created_by = 'demo' AND likely_cause IS NULL AND problem = 'Receipt not printing';
UPDATE fixes SET likely_cause = 'A line on the job card is still open, or the final invoice is not made yet.' WHERE created_by = 'demo' AND likely_cause IS NULL AND problem = 'Job card not closing';
UPDATE fixes SET likely_cause = 'Another branch or store is selected, or the part receipt is not posted.' WHERE created_by = 'demo' AND likely_cause IS NULL AND problem = 'Part stock showing zero';
UPDATE fixes SET likely_cause = 'The user ID is wrong, or the user is locked after many wrong tries.' WHERE created_by = 'demo' AND likely_cause IS NULL AND problem = 'Password reset fails';
UPDATE fixes SET likely_cause = 'The number, the branch or the tax code does not match any saved record.' WHERE created_by = 'demo' AND likely_cause IS NULL AND problem = 'Record not found';

-- Dashboard ke liye aur banavati types. Inke fix jaanboojhkar nahi hain, taaki dikhe ki kahan fix likhna baaki hai.
INSERT INTO categories(name) VALUES ('Estimate') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-201',id,'Estimate total not matching','estimate total not matching','Resolved','Removed the duplicate labour line, then saved the estimate again.','2026-11-04','SYNTHETIC' FROM categories WHERE lower(name)=lower('Estimate') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-202',id,'Estimate total not matching','estimate total not matching','Closed','Removed the duplicate labour line, then saved the estimate again.','2026-11-06','SYNTHETIC' FROM categories WHERE lower(name)=lower('Estimate') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Customer master') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-203',id,'Customer record created twice','customer record created twice','Resolved','Merged the two customer records.','2026-11-08','SYNTHETIC' FROM categories WHERE lower(name)=lower('Customer master') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-204',id,'Customer record created twice','customer record created twice','Closed','Merged the two customer records.','2026-11-10','SYNTHETIC' FROM categories WHERE lower(name)=lower('Customer master') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Appointment') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-205',id,'Appointment not visible in calendar','appointment not visible in calendar','Resolved','Selected the correct branch in the calendar.','2026-11-12','SYNTHETIC' FROM categories WHERE lower(name)=lower('Appointment') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-206',id,'Appointment not visible in calendar','appointment not visible in calendar','Closed','Selected the correct branch in the calendar.','2026-11-14','SYNTHETIC' FROM categories WHERE lower(name)=lower('Appointment') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Stock transfer') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-207',id,'Stock transfer not received at branch','stock transfer not received at branch','Resolved','Posted the pending transfer from the sending branch.','2026-11-16','SYNTHETIC' FROM categories WHERE lower(name)=lower('Stock transfer') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-208',id,'Stock transfer not received at branch','stock transfer not received at branch','Closed','Posted the pending transfer from the sending branch.','2026-11-18','SYNTHETIC' FROM categories WHERE lower(name)=lower('Stock transfer') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Reports') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-209',id,'Report download is empty','report download is empty','Resolved','Selected the correct date range and downloaded again.','2026-11-20','SYNTHETIC' FROM categories WHERE lower(name)=lower('Reports') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Vehicle history') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-210',id,'Vehicle history page not opening','vehicle history page not opening','Resolved',NULL,'2026-11-22','SYNTHETIC' FROM categories WHERE lower(name)=lower('Vehicle history') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Discount') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-211',id,'Discount not applied on final bill','discount not applied on final bill','Resolved','Got the discount approved, then opened the bill again.','2026-11-24','SYNTHETIC' FROM categories WHERE lower(name)=lower('Discount') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Warranty') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-212',id,'Claim status not updating','claim status not updating','Resolved',NULL,'2026-11-26','SYNTHETIC' FROM categories WHERE lower(name)=lower('Warranty') ON CONFLICT (ticket_no) DO NOTHING;
INSERT INTO categories(name) VALUES ('Customer message') ON CONFLICT DO NOTHING;
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source) SELECT 'DEMO-213',id,'SMS not sent to customer','sms not sent to customer','Resolved','Corrected the mobile number of the customer.','2026-11-03','SYNTHETIC' FROM categories WHERE lower(name)=lower('Customer message') ON CONFLICT (ticket_no) DO NOTHING;

-- Har bade type ke aur banavati tickets, taaki ek jaise 15 incidents dikh sakein.
INSERT INTO tickets(ticket_no,category_id,title,clean_text,status,resolution_notes,created_at,source)
SELECT v.no, c.id, v.title, lower(v.title), v.status, v.solution, v.day::date, 'SYNTHETIC' FROM (VALUES
('DEMO-301','IRN / e-invoice','IRN number not coming on invoice','Resolved','Corrected the customer GSTIN, then generated the IRN again.','2026-11-04'),
('DEMO-302','IRN / e-invoice','unable to generate IRN','Closed','Filled the missing customer address, then generated the IRN again.','2026-11-12'),
('DEMO-303','IRN / e-invoice','IRN generation failed for invoice','Closed','Corrected the customer GSTIN, then generated the IRN again.','2026-11-20'),
('DEMO-304','IRN / e-invoice','IRN blank after saving invoice','Resolved','Corrected the customer GSTIN, then generated the IRN again.','2026-11-03'),
('DEMO-305','IRN / e-invoice','e-invoice not generated','Closed','Filled the missing customer address, then generated the IRN again.','2026-11-11'),
('DEMO-306','IRN / e-invoice','IRN not showing in customer invoice','Closed',NULL,'2026-11-19'),
('DEMO-307','IRN / e-invoice','IRN pending from morning','Resolved','Corrected the customer GSTIN, then generated the IRN again.','2026-11-02'),
('DEMO-308','IRN / e-invoice','QR code and IRN missing','Closed','Filled the missing customer address, then generated the IRN again.','2026-11-10'),
('DEMO-309','IRN / e-invoice','IRN not genrated for credit bill','Closed','Corrected the customer GSTIN, then generated the IRN again.','2026-11-18'),
('DEMO-310','IRN / e-invoice','error while generating IRN','Resolved','Corrected the customer GSTIN, then generated the IRN again.','2026-11-26'),
('DEMO-311','IRN / e-invoice','IRN not getting created','Closed','Filled the missing customer address, then generated the IRN again.','2026-11-09'),
('DEMO-312','IRN / e-invoice','e-invoice failed for one customer','Closed',NULL,'2026-11-17'),
('DEMO-313','IRN / e-invoice','IRN no not available','Resolved','Corrected the customer GSTIN, then generated the IRN again.','2026-11-25'),
('DEMO-314','Job card','job card not getting closed','Resolved','Completed the open labour line, then closed the job card.','2026-11-17'),
('DEMO-315','Job card','job card close option disabled','Closed','Made the final invoice first, then closed the job card.','2026-11-25'),
('DEMO-316','Job card','error while closing job card','Closed','Completed the open labour line, then closed the job card.','2026-11-08'),
('DEMO-317','Job card','job card still open after billing','Resolved','Completed the open labour line, then closed the job card.','2026-11-16'),
('DEMO-318','Job card','not able to close job card today','Closed','Made the final invoice first, then closed the job card.','2026-11-24'),
('DEMO-319','Job card','job card closing failed','Closed',NULL,'2026-11-07'),
('DEMO-320','Job card','job card pending for closing','Resolved','Completed the open labour line, then closed the job card.','2026-11-15'),
('DEMO-321','Job card','old job card not closing','Closed','Made the final invoice first, then closed the job card.','2026-11-23'),
('DEMO-322','Job card','job card shows open line','Closed','Completed the open labour line, then closed the job card.','2026-11-06'),
('DEMO-323','Job card','cannot close job card after invoice','Resolved','Made the final invoice first, then closed the job card.','2026-11-14'),
('DEMO-324','Job card','job card stuck in open status','Closed','Made the final invoice first, then closed the job card.','2026-11-22'),
('DEMO-325','Job card','job card close not happening','Closed',NULL,'2026-11-05'),
('DEMO-326','Job card','two job cards not closing','Resolved','Completed the open labour line, then closed the job card.','2026-11-13'),
('DEMO-327','Payment / receipt','receipt print not coming','Resolved','Selected the correct printer and printed again.','2026-11-05'),
('DEMO-328','Payment / receipt','unable to print receipt','Closed','Switched the printer on and used Reprint.','2026-11-13'),
('DEMO-329','Payment / receipt','payment receipt not printing','Closed','Selected the correct printer and printed again.','2026-11-21'),
('DEMO-330','Payment / receipt','receipt printing blank page','Resolved','Selected the correct printer and printed again.','2026-11-04'),
('DEMO-331','Payment / receipt','receipt print option not working','Closed','Switched the printer on and used Reprint.','2026-11-12'),
('DEMO-332','Payment / receipt','advance receipt not printing','Closed',NULL,'2026-11-20'),
('DEMO-333','Payment / receipt','receipt not printed after payment','Resolved','Selected the correct printer and printed again.','2026-11-03'),
('DEMO-334','Payment / receipt','receipt print going to other printer','Closed','Switched the printer on and used Reprint.','2026-11-11'),
('DEMO-335','Payment / receipt','duplicate receipt print needed','Closed','Selected the correct printer and printed again.','2026-11-19'),
('DEMO-336','Payment / receipt','receipt print stuck','Resolved','Switched the printer on and used Reprint.','2026-11-02'),
('DEMO-337','Payment / receipt','cash receipt not printing','Closed','Switched the printer on and used Reprint.','2026-11-10'),
('DEMO-338','Payment / receipt','receipt print error','Closed',NULL,'2026-11-18'),
('DEMO-339','Parts / stock','stock showing zero for part','Resolved','Posted the pending part receipt.','2026-11-17'),
('DEMO-340','Parts / stock','part available but stock is nil','Closed','Selected the correct store location.','2026-11-25'),
('DEMO-341','Parts / stock','part stock not updated','Closed','Posted the pending part receipt.','2026-11-08'),
('DEMO-342','Parts / stock','stock not showing in store','Resolved','Posted the pending part receipt.','2026-11-16'),
('DEMO-343','Parts / stock','part stock mismatch in system','Closed','Selected the correct store location.','2026-11-24'),
('DEMO-344','Parts / stock','stock zero after part receipt','Closed',NULL,'2026-11-07'),
('DEMO-345','Parts / stock','part not showing in stock list','Resolved','Posted the pending part receipt.','2026-11-15'),
('DEMO-346','Parts / stock','wrong stock quantity for part','Closed','Selected the correct store location.','2026-11-23'),
('DEMO-347','Parts / stock','stock not reflecting','Closed','Posted the pending part receipt.','2026-11-06'),
('DEMO-348','Parts / stock','part stock showing less','Resolved','Selected the correct store location.','2026-11-14'),
('DEMO-349','Parts / stock','stock showing zero at branch','Closed','Selected the correct store location.','2026-11-22'),
('DEMO-350','Parts / stock','unable to issue part, stock zero','Closed',NULL,'2026-11-05'),
('DEMO-351','Login / access','password reset not working','Resolved','Waited 15 minutes, then used "Forgot password" one time.','2026-11-04'),
('DEMO-352','Login / access','unable to login','Closed','Typed the correct user ID with Caps Lock off.','2026-11-12'),
('DEMO-353','Login / access','user locked after wrong password','Closed','Waited 15 minutes, then used "Forgot password" one time.','2026-11-20'),
('DEMO-354','Login / access','forgot password link not working','Resolved','Waited 15 minutes, then used "Forgot password" one time.','2026-11-03'),
('DEMO-355','Login / access','login failed for new user','Closed','Typed the correct user ID with Caps Lock off.','2026-11-11'),
('DEMO-356','Login / access','password not accepted','Closed',NULL,'2026-11-19'),
('DEMO-357','Login / access','user id not working','Resolved','Waited 15 minutes, then used "Forgot password" one time.','2026-11-02'),
('DEMO-358','Login / access','cannot login from morning','Closed','Typed the correct user ID with Caps Lock off.','2026-11-10'),
('DEMO-359','Login / access','login page showing error','Closed','Waited 15 minutes, then used "Forgot password" one time.','2026-11-18'),
('DEMO-360','Login / access','reset password mail not received','Resolved','Typed the correct user ID with Caps Lock off.','2026-11-26'),
('DEMO-361','Login / access','account locked','Closed','Typed the correct user ID with Caps Lock off.','2026-11-09'),
('DEMO-362','Login / access','login access not given','Closed',NULL,'2026-11-17'),
('DEMO-363','General error','no record found error','Resolved','Entered the missing HSN code and saved the item.','2026-11-16'),
('DEMO-364','General error','record not found while searching','Closed','Selected the correct branch and searched again.','2026-11-24'),
('DEMO-365','General error','data not found on screen','Closed','Entered the missing HSN code and saved the item.','2026-11-07'),
('DEMO-366','General error','error record not available','Resolved','Entered the missing HSN code and saved the item.','2026-11-15'),
('DEMO-367','General error','search showing no record','Closed','Selected the correct branch and searched again.','2026-11-23'),
('DEMO-368','General error','record missing in list','Closed',NULL,'2026-11-06'),
('DEMO-369','General error','no data found for job card','Resolved','Entered the missing HSN code and saved the item.','2026-11-14'),
('DEMO-370','General error','tax code record not found','Closed','Selected the correct branch and searched again.','2026-11-22'),
('DEMO-371','General error','record not found in branch','Closed','Entered the missing HSN code and saved the item.','2026-11-05'),
('DEMO-372','General error','item record not found','Resolved','Selected the correct branch and searched again.','2026-11-13'),
('DEMO-373','General error','screen says record not found','Closed','Selected the correct branch and searched again.','2026-11-21'),
('DEMO-374','General error','old record not showing','Closed',NULL,'2026-11-04'),
('DEMO-375','General error','record not coming in search','Resolved','Entered the missing HSN code and saved the item.','2026-11-12')
) AS v(no,type,title,status,solution,day) JOIN categories c ON c.name = v.type ON CONFLICT (ticket_no) DO NOTHING;
