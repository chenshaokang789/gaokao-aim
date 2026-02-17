
import os

base_path = r"c:\Users\景宏晟\Documents\trae_projects\test\backend"
data_h2_path = os.path.join(base_path, "src", "main", "resources", "sql", "data-h2.sql")
seed_path = os.path.join(base_path, "colleges_seed.sql")

with open(data_h2_path, "r", encoding="utf-8") as f:
    original_lines = f.readlines()

# Find the split point. We want to keep everything up to the 211 section.
# The 211 section starts with "-- Representative 211 Universities (non-985)"
split_index = -1
for i, line in enumerate(original_lines):
    if "-- Representative 211 Universities (non-985)" in line:
        split_index = i
        break

if split_index != -1:
    kept_lines = original_lines[:split_index]
else:
    # If not found, assume we keep everything (this shouldn't happen based on previous reads)
    print("Warning: Split marker not found. Appending to end.")
    kept_lines = original_lines

with open(seed_path, "r", encoding="utf-8") as f:
    new_lines = f.readlines()

final_content = "".join(kept_lines) + "\n" + "".join(new_lines)

with open(data_h2_path, "w", encoding="utf-8") as f:
    f.write(final_content)

print(f"Merged SQL files. Total lines: {len(final_content.splitlines())}")
