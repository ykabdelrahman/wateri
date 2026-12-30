# Contributing to Wateri

## Report something

Search the existing issues first. For a bug, include the Wateri version, Android version, device
model, steps to reproduce it and what you expected to happen. Use sample data in screenshots and
check attachments for personal information before posting. Please report security issues through
[private vulnerability reporting](SECURITY.md).

## Make a change

1. Fork the repository and create a branch from `main`.
2. Follow the [build instructions](README.md#build-from-source) and make the change in the relevant
   [module](docs/ARCHITECTURE.md).
3. Run `./gradlew check` and tell reviewers which checks you ran. For UI changes, include screenshots
   or a short description of the behavior you verified.
4. Open a pull request with a clear description of the problem and the change. Link the issue if
   there is one. Discuss large changes in an issue before starting.

Wateri ships in English and Arabic. When changing UI text, update both string resources and check
right-to-left layout, dark mode and large text as applicable.
See the [localization guide](docs/LOCALIZATION.md) and [accessibility guide](docs/ACCESSIBILITY.md).

Use your own app identity and signing key if you distribute a fork. Set your own update endpoint
or remove the updater from that build. Keep local SDK paths, signing files and real user data
out of commits. Contributions are licensed under Wateri's [MIT License](LICENSE).
