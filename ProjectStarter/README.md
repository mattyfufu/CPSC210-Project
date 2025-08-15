# My Personal Project - Password Manager

## Project Overview

My project idea is a password manager. The application will allow a user to:
- generate random passwords 
- store the passwords in lists
- group them by nature
- have all other basic functionality (remove, override, search, etc.)

I will be the one using my project since I designed it for a problem that I was facing. However, other people with the same concern as mine (described below), can also use the application. As stated before, this project is of interest to me because it is something that I use on a daily basis. However, I have heard stories about data breaches on these password managers, which I find a bit disturbing. Therefore, I thought about making a password manager that is stored locally, and therefore is more secure to data breaches.

## User Stories

- As a user, I want to be able to generate a new randomly generated password and assign it to a website and username.
- As a user, I want to be able to add a password to different groups sorted by nature of the websites they are connected to.
- As a user, I want to be able to remove a password from a group and delete a password entirely.
- As a user, I want to be able to override a current password with a new password either by giving it my own password, or by letting it make a new one.
- As a user, I want to be able to view the different password/website groups as well as the individual passwords inside the lists/groups.
- As a user, I want to be able to search for a specific website and be given the password to it.
- As a user, I want to have the option to save my passsword manager with all of my current passwords to file.
- As a user, I want to have the option to load my password manager from file.

## Instructions for End User

- You can generate the first required action related to the user story "adding multiple Xs to a Y" by overriding a password by using the override password button on the password screen side menu.
- You can generate the second required action related to the user story "adding multiple Xs to a Y" by deleting a password by using the delete password button on the psasword screen side menu.
- You can locate my visual component by looking at the top right corner of my gui, where my logo will be displayed as an image.
- You can save the state of my application by clicking the save button on the main screen of the gui.
- You can reload the state of my application by clicking the load button on the main screen of the gui.

## Phase 4: Task 2

Fri Mar 28 00:59:14 PDT 2025  
Password group: 'social media' has been created.

Fri Mar 28 00:59:24 PDT 2025  
Password for website: 'instagram' with username: 'instagram_username' has been created.

Fri Mar 28 00:59:24 PDT 2025  
Password for website: 'instagram' has been added to the group: 'social media'.

Fri Mar 28 00:59:26 PDT 2025  
Password for website: 'instagram' has been generated.

Fri Mar 28 00:59:34 PDT 2025  
Password for website: 'snapchat' with username: 'snapchat_username' has been created.

Fri Mar 28 00:59:34 PDT 2025  
Password for website: 'snapchat' has been added to the group: 'social media'.

Fri Mar 28 00:59:36 PDT 2025  
Password for website: 'snapchat' has been generated.

Fri Mar 28 00:59:41 PDT 2025  
Password group: 'school' has been created.

Fri Mar 28 00:59:51 PDT 2025  
Password for website: 'ubc' with username: 'ubc_username' has been created.

Fri Mar 28 00:59:51 PDT 2025  
Password for website: 'ubc' has been added to the group: 'school'.

Fri Mar 28 01:00:09 PDT 2025  
Password for website: 'ubc' has been manually overridden.

Fri Mar 28 01:00:26 PDT 2025  
Password for website: 'snapchat' has been generated.

Fri Mar 28 01:00:26 PDT 2025  
Password for website: 'snapchat' has been overridden.

Fri Mar 28 01:00:39 PDT 2025  
Password for website: 'instagram' has been manually overridden.

Fri Mar 28 01:00:42 PDT 2025  
Password for website: 'snapchat' in group: 'social media' has been deleted.

## Phase 4: Task 3

If I had more time to work on my project and didn't have phase constraints, I could change it so that the UI portion of my project does not directly deal with saving and loading. This is because the UI package should solely focus on the user interface, and saving/loading is more of a backend endeavour. As such, I could introduce a new class into the persistance package, which specifically deals with data persistance, instead of having the UI classes initialize Json readers and writers and have methods in the classes dealing with data persistence rather in addition to UI. 

In addition, my UI class is a bit messy, as I have a console class, which contains the main method for the console app, however the main method for the GUI is built into the PasswordManagerUI class. There are two ways to clean this up - firstly, extracting the main method from the PasswordmanagerUI class into its own class which calls the constructor for PasswordManagerUI so that it aligns with my design for the console app - or secondly, take the main method from the Console class and directly put it into the PasswordApp class to align with my implementation for the GUI. This would just make things a lot cleaner as there wouldn't be two different implementations for the two UI types.