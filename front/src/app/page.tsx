"use client";

import {Input} from "@/components/ui/input";
import {Slider} from "@/components/ui/slider";
import {Field, FieldDescription, FieldError, FieldGroup, FieldLabel, FieldSet} from "@/components/ui/field";
import {Switch} from "@/components/ui/switch";
import {LoadingButton} from "@/components/custom/loading-button";
import {Controller, SubmitHandler, useForm} from "react-hook-form";
import {SearchPayload, SearchResult} from "@/types/search";
import {useState} from "react";
import {useSearch} from "@/hooks/useSearch";
import {ResultCard} from "@/components/feature/result-card";
import {Separator} from "@/components/ui/separator";

export default function Home() {

  const [searchPayload, setSearchPayload] = useState<SearchPayload | null>(null);
  const {
    control,
    watch,
    handleSubmit,
    formState: {errors},
  } = useForm<SearchPayload>({
    defaultValues: {
      file: undefined,
      reranking: false,
      candidateSize: 20,
      limit: 5,
    }
  });
  const {data, isLoading} = useSearch(searchPayload);

  const isRerankingEnabled = watch("reranking");
  const onSubmit: SubmitHandler<SearchPayload> = (data) => {
    setSearchPayload(data);
  }

  return (
    <main className="flex min-h-screen flex-col items-center p-24">
      <header className="mb-8">
        <h1 className="text-xl">Image Similarity POC</h1>
      </header>
      <form className="w-full max-w-md" onSubmit={handleSubmit(onSubmit)}>
        <FieldSet>
          <FieldGroup>
            <Controller
              control={control}
              name="file"
              rules={{required: "Image is required"}}
              render={({field, fieldState}) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel>Input image</FieldLabel>
                  <Input
                    aria-label="image"
                    accept="image/*"
                    placeholder="Enter image URL"
                    type="file"
                    onChange={(e) => {
                      const actualFile = e.target.files?.[0];
                      if (actualFile) {
                        field.onChange(actualFile);
                      }
                    }}
                  />
                  {errors.file && (
                    <FieldError>
                      {errors.file.message}
                    </FieldError>
                  )}
                </Field>
              )}
            />
            <Controller
              control={control}
              name="reranking"
              render={({field}) => (
                <Field>
                  <FieldLabel>Reranking</FieldLabel>
                  <Switch checked={field.value} onCheckedChange={field.onChange}/>
                </Field>
              )}
            />
            {isRerankingEnabled && (
              <Controller
                control={control}
                name="candidateSize"
                render={({field}) => (
                  <Field>
                    <FieldLabel>Reranking candidate</FieldLabel>
                    <Slider
                      defaultValue={[field.value]}
                      min={10}
                      max={100}
                      step={5}
                      onValueChange={(vals) => field.onChange(vals[0])}
                    />
                    <FieldDescription>
                      Current size : {field.value}
                    </FieldDescription>
                  </Field>
                )}
              />
            )}
            <Controller
              control={control}
              name="limit"
              render={({field}) => (
                <Field>
                  <FieldLabel>Max results returned</FieldLabel>
                  <Slider
                    defaultValue={[field.value]}
                    min={1}
                    max={10}
                    step={1}
                    onValueChange={(vals) => field.onChange(vals[0])}
                  />
                  <FieldDescription>
                    Limit : {field.value}
                  </FieldDescription>
                </Field>
              )}
            />
            <Field>
              <LoadingButton isLoading={isLoading}>Search</LoadingButton>
            </Field>
          </FieldGroup>
        </FieldSet>
      </form>
      <Separator className="mb-4 mt-4"/>
      {data && data.length > 0 && (
        <section className="flex flex-row flex-wrap gap-4">
          {data.map((result: SearchResult) => <ResultCard result={result} key={result.uuid}/>)}
        </section>
      )}
    </main>
  );
}
