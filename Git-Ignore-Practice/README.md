# Git Ignore Practice

## What is Git Ignore?

Git Ignore is used to tell Git which files and folders should not be tracked.

## Purpose

Some files should not be uploaded to GitHub, such as:
- Secret files
- Password files
- Log files
- Temporary files

## Practical Example

In this practice, I created a file named `secret.txt`.

Inside `.gitignore`, I added:

```gitignore
secret.txt
```

This tells Git to ignore `secret.txt`.

## Verification

I used the following command:

```powershell
git check-ignore -v secret.txt
```

Git confirmed that `secret.txt` is ignored.

## Learning Outcome

I learned how to create a `.gitignore` file, add ignore rules, and verify whether Git ignores a file.
